# avoid conflicts in case there is a file named, for exmpale, "clean"
.PHONY: compile watch clean

# compile in a temporary container
compile: 
	docker compose run --rm compile

# start the service interactively
watch:
	docker compose --profile dev up watch

# start the cleaning process and remove the container once finished
clean:
	docker compose --profile tools run --rm clean
	