module "eks" {
  source  = "terraform-aws-modules/eks/aws"
  version = "~> 20.24"

  cluster_name    = var.cluster_name
  cluster_version = var.kubernetes_version

  vpc_id     = module.vpc.vpc_id
  subnet_ids = module.vpc.private_subnets

  cluster_endpoint_public_access = true

  eks_managed_node_groups = {
    default = {
      instance_types = var.eks_node_instance_types
      min_size       = var.eks_node_min_size
      max_size       = var.eks_node_max_size
      desired_size   = var.eks_node_desired_size
      capacity_type  = "ON_DEMAND"

      labels = {
        workload = "chargehub"
      }
    }
  }

  # Permite que Service Accounts do Kubernetes assumam roles IAM (IRSA),
  # usado pelo chargehub-sa para aceder ao MSK (IAM auth) e Secrets Manager
  enable_irsa = true

  cluster_addons = {
    coredns                = { most_recent = true }
    kube-proxy              = { most_recent = true }
    vpc-cni                 = { most_recent = true }
    aws-ebs-csi-driver      = { most_recent = true }
  }
}

# Role IRSA usada pelos pods do ChargeHub (station/booking/payment/notification)
# para autenticar no MSK via IAM e ler segredos do Secrets Manager.
module "chargehub_irsa_role" {
  source  = "terraform-aws-modules/iam/aws//modules/iam-role-for-service-accounts-eks"
  version = "~> 5.44"

  role_name = "chargehub-eks-role"

  oidc_providers = {
    main = {
      provider_arn               = module.eks.oidc_provider_arn
      namespace_service_accounts = ["chargehub:chargehub-sa"]
    }
  }
}

resource "aws_iam_role_policy_attachment" "chargehub_msk_access" {
  role       = module.chargehub_irsa_role.iam_role_name
  policy_arn = aws_iam_policy.msk_iam_access.arn
}

resource "aws_iam_role_policy_attachment" "chargehub_secrets_access" {
  role       = module.chargehub_irsa_role.iam_role_name
  policy_arn = aws_iam_policy.secrets_manager_read.arn
}

resource "aws_iam_policy" "msk_iam_access" {
  name = "chargehub-msk-iam-access"
  policy = jsonencode({
    Version = "2012-10-17"
    Statement = [{
      Effect = "Allow"
      Action = [
        "kafka-cluster:Connect",
        "kafka-cluster:AlterCluster",
        "kafka-cluster:DescribeCluster",
        "kafka-cluster:*Topic*",
        "kafka-cluster:WriteData",
        "kafka-cluster:ReadData",
        "kafka-cluster:AlterGroup",
        "kafka-cluster:DescribeGroup"
      ]
      Resource = "*"
    }]
  })
}

resource "aws_iam_policy" "secrets_manager_read" {
  name = "chargehub-secrets-read"
  policy = jsonencode({
    Version = "2012-10-17"
    Statement = [{
      Effect   = "Allow"
      Action   = ["secretsmanager:GetSecretValue", "secretsmanager:DescribeSecret"]
      Resource = "arn:aws:secretsmanager:${var.aws_region}:*:secret:chargehub/*"
    }]
  })
}
