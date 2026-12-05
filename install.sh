#!/bin/sh
mvn clean package;

echo "Deploying struts-seasar-demo.war to tomcat-8.5.100/webapps/"
rm -rf ~/tomcat-8.5.100/webapps/struts-seasar-demo
cp target/struts-seasar-demo.war ~/tomcat-8.5.100/webapps/

echo "Restarting tomcat-8.5.100"

sh ~/tomcat-8.5.100/bin/shutdown.sh
sh ~/tomcat-8.5.100/bin/startup.sh

echo "Done!"
