# Dockerfile — kem_lanh_shopping (JSP/Servlet, Tomcat 10.1, Java 21)
# Dat o thu muc goc cua project kem_lanh_shopping (cung cap voi build.xml, database.sql).
# Build bang javac truc tiep tu src/java, khong can NetBeans/Ant tren Render.
# LUU Y: file nay duoc soan ngay 09/12/2026, CHUA duoc chay thu `docker build`
# tren may nay (may nay khong co Docker/Java). Hay chay thu o local truoc khi day len Render.
# Xem DEPLOY-GUIDE.md trong cung thu muc.

FROM eclipse-temurin:21-jdk-jammy AS build
WORKDIR /build
COPY src ./src
COPY web ./web
RUN mkdir -p /tmp/classes \
    && find src/java -name "*.java" > /tmp/sources.txt \
    && wc -l /tmp/sources.txt \
    && javac -encoding UTF-8 -cp "web/WEB-INF/lib/*" -d /tmp/classes @/tmp/sources.txt

FROM tomcat:10.1-jdk21-temurin
RUN rm -rf /usr/local/tomcat/webapps/*
COPY --from=build /build/web /usr/local/tomcat/webapps/kem_lanh_shopping
COPY --from=build /tmp/classes /usr/local/tomcat/webapps/kem_lanh_shopping/WEB-INF/classes
COPY docker-entrypoint.sh /usr/local/tomcat/docker-entrypoint.sh
RUN chmod +x /usr/local/tomcat/docker-entrypoint.sh
EXPOSE 8080
CMD ["sh", "/usr/local/tomcat/docker-entrypoint.sh"]
