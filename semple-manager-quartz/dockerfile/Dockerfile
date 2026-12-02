FROM java:8
MAINTAINER  leven
ADD . /usr/local/service/semple-manager-quartz/
WORKDIR /usr/local/service/semple-manager-quartz/
VOLUME ["/usr/local/service/logs/semple-manager-quartz/"]
RUN \
    echo "Asia/Shanghai" > /etc/timezone && \
    chmod +x /usr/local/service/semple-manager-quartz/semple-manager-quartz.sh
#CMD ["/usr/local/service/semple-manager-base/semple-manager-base.sh"]
ENTRYPOINT ["java","-Xms512m","-Xmx512m","-XX:+HeapDumpOnOutOfMemoryError","-XX:HeapDumpPath=/usr/local/service/logs/semple-manager-quartz/heap.hprof","-jar","/usr/local/service/semple-manager-quartz/semple-manager-quartz.jar"]