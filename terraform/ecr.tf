# Um repositorio ECR por microservice, com scan automatico de
# vulnerabilidades e politica de lifecycle para nao acumular imagens antigas.

locals {
  services = ["station-service", "booking-service", "payment-service", "notification-service", "api-gateway"]
}

resource "aws_ecr_repository" "service" {
  for_each             = toset(local.services)
  name                 = "chargehub/${each.value}"
  image_tag_mutability = "IMMUTABLE"

  image_scanning_configuration {
    scan_on_push = true
  }
}

resource "aws_ecr_lifecycle_policy" "service" {
  for_each   = toset(local.services)
  repository = aws_ecr_repository.service[each.value].name

  policy = jsonencode({
    rules = [{
      rulePriority = 1
      description  = "Manter apenas as ultimas 15 imagens"
      selection = {
        tagStatus   = "any"
        countType   = "imageCountMoreThan"
        countNumber = 15
      }
      action = { type = "expire" }
    }]
  })
}
