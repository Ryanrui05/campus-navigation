startServer:
	javac -cp .:../junit5.jar *.java
	java -cp .:../junit5.jar WebApp 8000
runAllTests:
	javac -cp .:../junit5.jar *.java
	java -jar ../junit5.jar --class-path . --scan-class-path

clean:
	rm -f *.class
