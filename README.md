
command to build docker image

./mvnw -pl catalog-service spring-boot:build-image -DskipTests

catalog service

command to build docker image

./mvnw -pl catalog-service spring-boot:build-image -DskipTests
<dockerImageName>projectms-${project.artifactId}</dockerImageName>

name must in lower case

<plugin>
				<groupId>org.springframework.boot</groupId>
				<artifactId>spring-boot-maven-plugin</artifactId>
				<configuration>
					<image>
						<name>${dockerImageName}</name>
					</image>
				</configuration>