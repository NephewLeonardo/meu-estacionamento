package com.yby.estacionamento;

import com.yby.estacionamento.controller.MainController;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class MeuEstacionamentoApplication extends Application {

    private ConfigurableApplicationContext context;

    @Override
    public void init() {
        context = new SpringApplicationBuilder(MeuEstacionamentoApplication.class)
                .headless(false)
                .web(WebApplicationType.NONE)
                .run(getParameters().getRaw().toArray(new String[0]));
    }

    @Override
    public void start(Stage primaryStage) {
        MainController controller = context.getBean(MainController.class);
        Scene scene = controller.createScene(primaryStage);
        primaryStage.setTitle("Meu Estacionamento - YBY STUDIOS GROUP");
        primaryStage.setMinWidth(1080);
        primaryStage.setMinHeight(720);
        primaryStage.setScene(scene);
        primaryStage.show();
        primaryStage.setOnCloseRequest(event -> {
            controller.onClose();
            Platform.exit();
        });
    }

    @Override
    public void stop() {
        if (context != null) {
            context.close();
        }
    }
}
