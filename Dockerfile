# Test runner image: Maven + JDK 17 with dependencies baked in. It drives an Appium server elsewhere
# (docker-compose's emulator container, a device farm, or a host machine), so it needs neither Android SDK nor KVM.
FROM maven:3.9-eclipse-temurin-17 AS deps
WORKDIR /framework
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

FROM maven:3.9-eclipse-temurin-17
WORKDIR /framework
COPY --from=deps /root/.m2 /root/.m2
COPY pom.xml .
COPY src ./src
ENV MOBILE_APPIUM_START=false \
    MOBILE_TARGET=local \
    MOBILE_PLATFORM=android \
    MOBILE_PROFILE=android-emulator
ENTRYPOINT ["mvn", "-B", "-o", "test"]
CMD ["-Dsuite=smoke"]
