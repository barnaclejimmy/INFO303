FROM eclipse-temurin:8-jre-jammy

ENV \
	SPARK_VERSION="3.2.4" \
	HADOOP_VERSION="2.7" \
	SPARK_INSTALL="/usr/local" \
	PYSPARK_DRIVER_PYTHON="jupyter" \
	PYSPARK_DRIVER_PYTHON_OPTS="notebook --ip=0.0.0.0 --port=8080"\
	JAVA_HOME="/opt/java/openjdk"

RUN \
	apt-get update \
	&& apt-get install --yes --no-install-recommends git python3-pip libzmq3-dev unzip \
	&& pip3 install --upgrade pip \
	&& pip install numpy jupyter

# downgrade tornado to 6.2 since 6.3.1 doesn't work with Jupyter
RUN pip install --force-reinstall -v --force-reinstall -v "tornado==6.2"

# download, extract, and symlink spark
RUN \
	cd $SPARK_INSTALL \
	&& wget -q --show-progress --progress=bar:force:noscroll https://dlcdn.apache.org/spark/spark-$SPARK_VERSION/spark-$SPARK_VERSION-bin-hadoop$HADOOP_VERSION.tgz \
	&& cd $SPARK_INSTALL \
	&& tar xzf spark-$SPARK_VERSION-bin-hadoop$HADOOP_VERSION.tgz \
	&& ln -s spark-$SPARK_VERSION-bin-hadoop$HADOOP_VERSION spark

# download graphframes JAR into spark's jars folder
RUN \
	cd $SPARK_INSTALL/spark/jars \
	&& wget -q --show-progress --progress=bar:force:noscroll https://repos.spark-packages.org/graphframes/graphframes/0.8.2-spark3.2-s_2.12/graphframes-0.8.2-spark3.2-s_2.12.jar

# clean up
RUN \
	rm -rf /tmp/* \
	&& rm -rf /var/cache/* \
	&& rm -rf /root/.cache \
	&& rm -rf /var/lib/apt/lists/* \
	&& rm -f spark-$SPARK_VERSION-bin-hadoop$HADOOP_VERSION.tgz

RUN adduser --disabled-password --uid 1000 pyspark
USER pyspark
WORKDIR /home/pyspark

CMD /usr/local/spark/bin/pyspark --master "local[*]" --py-files /usr/local/spark/jars/graphframes-0.8.2-spark3.2-s_2.12.jar
