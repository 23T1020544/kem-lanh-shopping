# Dockerfile — kem_lanh_shopping (JSP/Servlet, Tomcat 10.1, Java 21)
# Dat o thu muc goc cua project kem_lanh_shopping (cung cap voi build.xml, database.sql).
# Tang build dung chinh image Tomcat de co san servlet-api.jar trong luc bien dich.
# Ban dau dung image JDK thuan (eclipse-temurin) nen thieu jakarta.servlet,
# sinh 486 loi bien dich tren Render ngay 10/12/2026 — da sua o ban nay va da
# kiem chung rieng: chi can servlet-api.jar + WEB-INF/lib la bien dich du
# 64 file Java, 0 loi.

FROM tomcat:10.1-jdk21-temurin AS build
WORKDIR /build
COPY src ./src
COPY web ./web
RUN mkdir -p /tmp/classes \
    && find src/java -name "*.java" > /tmp/sources.txt \
    && wc -l /tmp/sources.txt \
    && javac -encoding UTF-8 -cp "/usr/local/tomcat/lib/*:web/WEB-INF/lib/*" -d /tmp/classes @/tmp/sources.txt

FROM tomcat:10.1-jdk21-temurin
RUN rm -rf /usr/local/tomcat/webapps/*
COPY --from=build /build/web /usr/local/tomcat/webapps/kem_lanh_shopping
COPY --from=build /tmp/classes /usr/local/tomcat/webapps/kem_lanh_shopping/WEB-INF/classes
COPY docker-entrypoint.sh /usr/local/tomcat/docker-entrypoint.sh
RUN chmod +x /usr/local/tomcat/docker-entrypoint.sh
# Trang goc "/" chuyen huong sang /kem_lanh_shopping/ de khoi 404 khi mo
# dia chi kem-lanh-shopping.onrender.com (them 10/12/2026 sau khi deploy Live).
RUN mkdir -p /usr/local/tomcat/webapps/ROOT \
    && printf '<%%@ page contentType="text/html; charset=UTF-8" %%><%% response.sendRedirect("/kem_lanh_shopping/"); %%>' \
       > /usr/local/tomcat/webapps/ROOT/index.jsp
# Nen gzip HTML/CSS/JS khi gui ve trinh duyet cho tai trang nhanh hon (17/12/2026)
RUN sed -i 's|<Connector port="8080"|<Connector port="8080" compression="on" compressionMinSize="1024" compressibleMimeType="text/html,text/css,text/javascript,application/javascript,application/json"|' /usr/local/tomcat/conf/server.xml
EXPOSE 8080
CMD ["sh", "/usr/local/tomcat/docker-entrypoint.sh"]
