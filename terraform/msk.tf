# Amazon MSK (Kafka gerido) com autenticacao IAM - evita gerir
# passwords/SASL manualmente e integra-se com o IRSA do EKS.

resource "aws_security_group" "msk" {
  name_prefix = "chargehub-msk-"
  vpc_id      = module.vpc.vpc_id

  ingress {
    description     = "Kafka (IAM auth) a partir dos nodes EKS"
    from_port       = 9098
    to_port         = 9098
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

resource "aws_msk_cluster" "chargehub" {
  cluster_name           = "chargehub-msk"
  kafka_version           = "3.7.x"
  number_of_broker_nodes  = var.msk_broker_count

  broker_node_group_info {
    instance_type   = var.msk_instance_type
    client_subnets  = module.vpc.private_subnets
    security_groups = [aws_security_group.msk.id]

    storage_info {
      ebs_storage_info {
        volume_size = 200
      }
    }
  }

  client_authentication {
    sasl {
      iam = true
    }
  }

  encryption_info {
    encryption_in_transit {
      client_broker = "TLS"
      in_cluster    = true
    }
  }

  enhanced_monitoring = var.environment == "production" ? "PER_TOPIC_PER_BROKER" : "DEFAULT"
}

output "msk_bootstrap_brokers_iam" {
  description = "Endpoint de bootstrap Kafka (autenticacao IAM) - usar em global.kafka.bootstrapServers no Helm"
  value       = aws_msk_cluster.chargehub.bootstrap_brokers_sasl_iam
}
