import paho.mqtt.client as mqtt

broker = "broker.hivemq.com"
topic = "buet/cse/2105137/led" # TODO: Put the same topic you used in the ESP code

client = mqtt.Client()
client.connect(broker)

# TODO: the following is an example of publishing a message. You have to modify it so that the python code will run infinitely and wait for i from keyboard. If user presses 'y', it will send "ON"; it will send "OFF" if 'n' is pressed. The program will terminate if user presses 'q'.


while True:
    i = input("Enter your input:")
    
    if i == 'y':
        client.publish(topic, "Light On")
    elif i == 'n':
        client.publish(topic, "Light Off")    
    elif i == 'q':
        print("Exiting program.")
        break
    else:
        print("Invalid i. Please try again.")


