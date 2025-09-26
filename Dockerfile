
# 第一部分 基础镜像部分
FROM openjdk:17-jdk

# 第2部分： 维护者信息
LABEL maintainer="zh"

# 第3部分： 镜像操作指令
ADD *.jar /dokit.jar

# 配置项目环境变量
# ENV APP_OPTS="--spring.profiles.active=dev"
ENV JVM_OPT="-Duser.timezone=Asia/Shanghai -Xms128m -Xmx128m"

# 暴露端口
EXPOSE 7090

COPY application.yml /config/application.yml
# 第4部分： 设置容器启动时的命令
# ENTRYPOINT ["sh", "-c", "java $JVM_OPT -jar /dokit.jar"]
ENTRYPOINT ["java", "-jar", "/dokit.jar", "--spring.config.location=/config/application.yml"]