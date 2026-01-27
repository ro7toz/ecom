$services = @(
    @{ Name = "service-discovery"; Port = 8761 },
    @{ Name = "cloud-config"; Port = 9296 },
    @{ Name = "api-gateway"; Port = 8200 },
    @{ Name = "proxy-client"; Port = 8085 },
    @{ Name = "user-service"; Port = 8700 },
    @{ Name = "product-service"; Port = 8710 },
    @{ Name = "order-service"; Port = 8701 },
    @{ Name = "shipping-service"; Port = 8082 },
    @{ Name = "payment-service"; Port = 8080 },
    @{ Name = "favourite-service"; Port = 8083 },
    @{ Name = "notification-service"; Port = 8086 }
)

$template = @"
apiVersion: apps/v1
kind: Deployment
metadata:
  name: {{NAME}}
  labels:
    app: {{NAME}}
spec:
  replicas: 1
  selector:
    matchLabels:
      app: {{NAME}}
  template:
    metadata:
      labels:
        app: {{NAME}}
    spec:
      containers:
      - name: {{NAME}}
        image: {{NAME}}:latest
        imagePullPolicy: IfNotPresent
        ports:
        - containerPort: {{PORT}}
        env:
        - name: SPRING_PROFILES_ACTIVE
          value: dev
        - name: SPRING_CONFIG_IMPORT
          value: "optional:configserver:http://cloud-config:9296"
        - name: EUREKA_CLIENT_SERVICEURL_DEFAULTZONE
          value: "http://service-discovery:8761/eureka/"
---
apiVersion: v1
kind: Service
metadata:
  name: {{NAME}}
spec:
  selector:
    app: {{NAME}}
  ports:
    - protocol: TCP
      port: {{PORT}}
      targetPort: {{PORT}}
  type: ClusterIP
"@

New-Item -ItemType Directory -Force -Path "k8s"

foreach ($svc in $services) {
    $content = $template -replace "\{\{NAME\}\}", $svc.Name -replace "\{\{PORT\}\}", $svc.Port
    $file = "k8s\$($svc.Name).yaml"
    Set-Content -Path $file -Value $content
    Write-Host "Created $file"
}
