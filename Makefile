.PHONY: unit smoke regression ios report app-android app-ios lint

unit:                 ## framework unit tests, no device needed
	mvn -B test -Dsuite=unit

app-android:          ## download the Android app under test into ./apps
	scripts/download-app.sh android

app-ios:              ## download the iOS simulator app under test into ./apps
	scripts/download-app.sh ios

smoke: app-android    ## smoke suite on a running Android emulator (framework starts Appium)
	mvn -B test -Dsuite=smoke -Dplatform=android -Dprofile=android-emulator

regression: app-android
	mvn -B test -Dsuite=regression -Dplatform=android -Dprofile=android-emulator

ios: app-ios          ## smoke suite on a booted iOS simulator
	mvn -B test -Dsuite=smoke -Dplatform=ios -Dprofile=ios-simulator

report:               ## build and open the Allure report
	mvn -B allure:serve

lint:                 ## compile with -Werror (the compiler is the linter)
	mvn -B -q test-compile
