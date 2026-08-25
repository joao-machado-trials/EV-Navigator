{{/* Nome completo de um recurso para um servico especifico */}}
{{- define "chargehub.fullname" -}}
{{- .svc.name -}}
{{- end -}}

{{/* Labels comuns aplicados a todos os recursos de um servico */}}
{{- define "chargehub.labels" -}}
app.kubernetes.io/name: {{ .svc.name }}
app.kubernetes.io/part-of: chargehub
app.kubernetes.io/managed-by: helm
app.kubernetes.io/version: {{ $.Values.global.imageTag | quote }}
chargehub.io/environment: {{ $.Values.global.environment }}
{{- end -}}

{{/* Selector labels (subconjunto estavel usado por Service/Deployment) */}}
{{- define "chargehub.selectorLabels" -}}
app.kubernetes.io/name: {{ .svc.name }}
{{- end -}}
