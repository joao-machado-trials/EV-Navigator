variable "aws_region" {
  description = "Regiao AWS de deploy"
  type        = string
  default     = "eu-west-1"
}

variable "environment" {
  description = "Nome do ambiente (staging | production)"
  type        = string
  default     = "production"
}

variable "cluster_name" {
  description = "Nome do cluster EKS"
  type        = string
  default     = "chargehub-eks"
}

variable "kubernetes_version" {
  type    = string
  default = "1.30"
}

variable "vpc_cidr" {
  type    = string
  default = "10.20.0.0/16"
}

variable "azs" {
  type    = list(string)
  default = ["eu-west-1a", "eu-west-1b", "eu-west-1c"]
}

variable "eks_node_instance_types" {
  type    = list(string)
  default = ["t3.large"]
}

variable "eks_node_min_size" {
  type    = number
  default = 3
}

variable "eks_node_max_size" {
  type    = number
  default = 9
}

variable "eks_node_desired_size" {
  type    = number
  default = 3
}

variable "rds_instance_class" {
  type    = string
  default = "db.t3.medium"
}

variable "rds_allocated_storage" {
  type    = number
  default = 50
}

variable "msk_instance_type" {
  type    = string
  default = "kafka.m5.large"
}

variable "msk_broker_count" {
  description = "Numero total de brokers (deve ser multiplo do numero de AZs)"
  type        = number
  default     = 3
}

variable "microservice_databases" {
  description = "Uma base de dados RDS por microservice (database-per-service)"
  type        = list(string)
  default     = ["station_db", "booking_db", "payment_db", "notification_db"]
}
