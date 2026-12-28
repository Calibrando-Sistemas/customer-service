FROM eclipse-temurin:17-jdk-alpine
WORKDIR /app
COPY target/customer-service.jar app-customer.jar
EXPOSE 9000
CMD ["java", "-jar", "app-customer.jar"]
