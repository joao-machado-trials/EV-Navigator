terraform {
  required_version = ">= 1.7"

  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = "~> 5.60"
    }
  }

  # Backend remoto recomendado para producao (estado partilhado pela equipa
  # e pelo pipeline de CI/CD). Substituir pelo bucket/tabela reais.
  backend "s3" {
    bucket         = "chargehub-terraform-state"
    key            = "chargehub/prod/terraform.tfstate"
    region         = "eu-west-1"
    dynamodb_table = "chargehub-terraform-locks"
    encrypt        = true
  }
}

provider "aws" {
  region = var.aws_region
  default_tags {
    tags = {
      Project     = "chargehub"
      Environment = var.environment
      ManagedBy   = "terraform"
    }
  }
}
