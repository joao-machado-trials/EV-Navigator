# Uma instancia RDS PostgreSQL por microservice (database-per-service),
# cada uma na sua propria subnet privada de base de dados, sem acesso
# publico. As passwords sao geradas aleatoriamente e guardadas no
# AWS Secrets Manager - nunca em texto simples no Terraform state partilhado
# nem em ficheiros de configuracao versionados.

resource "aws_security_group" "rds" {
  name_prefix = "chargehub-rds-"
  vpc_id      = module.vpc.vpc_id

  ingress {
    description     = "PostgreSQL a partir dos nodes EKS"
    from_port       = 5432
    to_port         = 5432
    protocol        = "tcp"
    security_groups = [module.eks.node_security_group_id]
  }

  egress {
    from_port   = 0
    to_port     = 0
    protocol    = "-1"
    cidr_blocks = ["0.0.0.0/0"]
  }
}

resource "random_password" "db_password" {
  for_each = toset(var.microservice_databases)
  length   = 24
  special  = false
}

resource "aws_secretsmanager_secret" "db_credentials" {
  for_each = toset(var.microservice_databases)
  name     = "chargehub/${each.value}/credentials"
}

resource "aws_secretsmanager_secret_version" "db_credentials" {
  for_each  = toset(var.microservice_databases)
  secret_id = aws_secretsmanager_secret.db_credentials[each.value].id
  secret_string = jsonencode({
    username = "${each.value}_user"
    password = random_password.db_password[each.value].result
    host     = aws_db_instance.microservice_db[each.value].address
    port     = 5432
    dbname   = each.value
  })
}

resource "aws_db_instance" "microservice_db" {
  for_each = toset(var.microservice_databases)

  identifier     = replace("chargehub-${each.value}", "_", "-")
  engine         = "postgres"
  engine_version = "16.4"
  instance_class = var.rds_instance_class

  allocated_storage     = var.rds_allocated_storage
  max_allocated_storage = var.rds_allocated_storage * 4
  storage_type          = "gp3"
  storage_encrypted     = true

  db_name  = each.value
  username = "${each.value}_user"
  password = random_password.db_password[each.value].result

  db_subnet_group_name   = module.vpc.database_subnet_group_name
  vpc_security_group_ids = [aws_security_group.rds.id]

  multi_az                = var.environment == "production"
  backup_retention_period = var.environment == "production" ? 7 : 1
  deletion_protection     = var.environment == "production"
  skip_final_snapshot     = var.environment != "production"
  final_snapshot_identifier = var.environment == "production" ? "chargehub-${each.value}-final" : null

  performance_insights_enabled = var.environment == "production"
}
