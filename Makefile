startServer:
	javac *.java
	java WebApp

runAllTests:
	javac -cp .:../junit5.jar *.java
	java -jar ../junit5.jar --class-path . --scan-class-path

clean:
	rm -f *.class
