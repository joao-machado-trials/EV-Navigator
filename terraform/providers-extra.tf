# Provider adicional necessario para gerar passwords aleatorias (random_password)
terraform {
  required_providers {
    random = {
      source  = "hashicorp/random"
      version = "~> 3.6"
    }
  }
}
