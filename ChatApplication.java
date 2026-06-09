package com.chat;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Environment;
import java.net.InetAddress;
import java.net.UnknownHostException;

@SpringBootApplication
public class ChatApplication {
    public static void main(String[] args) throws UnknownHostException {
        ConfigurableApplicationContext context = SpringApplication.run(ChatApplication.class, args);
        Environment env = context.getEnvironment();
        String ip = InetAddress.getLocalHost().getHostAddress();
        String port = env.getProperty("server.port");
        System.out.println("\n=======================================");
        System.out.println("聊天室服务端启动成功！");
        System.out.println("局域网内访问地址：http://" + ip + ":" + port);
        System.out.println("WebSocket 端点：ws://" + ip + ":" + port + "/ws");
        System.out.println("=======================================\n");
    }
}