.PHONY: connect-mumu connect

# 方式1: make connect-mumu (推荐，最简单)
connect-mumu:
	adb connect 127.0.0.1:5555

# 方式2: make connect device=mumu (标准 Makefile 语法)
connect:
	@if [ "$(device)" = "mumu" ]; then \
		adb connect 127.0.0.1:5555; \
	else \
		echo "Usage: make connect device=<device_name>"; \
		echo "Example: make connect device=mumu"; \
	fi
