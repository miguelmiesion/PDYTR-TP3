package groupchat;

import io.grpc.stub.StreamObserver;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static java.lang.Thread.sleep;

public class ChatServiceImpl extends ChatServiceGrpc.ChatServiceImplBase {
    private List<String> activeUsers = new ArrayList<>();

    @Override
    public StreamObserver<ChatServiceOuterClass.ConnectRequest> connect (StreamObserver<ChatServiceOuterClass.ConnectResponse> responseObserver) {
        
        return new StreamObserver<ChatServiceOuterClass.ConnectRequest>() {
        private boolean initialized = false;
        private String clientName;
        
        @Override
        public void onNext(ChatServiceOuterClass.ConnectRequest request) {
            if (!initialized) {
                // PRIMER MENSAJE: Inicialización
                clientName = request.getClientName();
                System.out.println("Usuario intentando conectar: " + clientName);
                
                boolean canConnect = activeUsers.contains(clientName);
                
                if (!canConnect) {
                    responseObserver.onError(
                        Status.PERMISSION_DENIED
                            .withDescription("ClientName provided is already being used, change it and try again.")
                            .asException()
                    );
                    return;
                }
                
                // Enviar respuesta de bienvenida
                ChatServiceOuterClass.ConnectResponse welcome = ChatServiceOuterClass.ConnectResponse.newBuilder()
                    .setGreeting("Bienvenido " + clientName)
                    .setSuccess(true)
                    .build();
                responseObserver.onNext(welcome);
                
                initialized = true;
                
            } else {
                // MENSAJES POSTERIORES: Logica normal
                if (request.getHeartbeat()) {
                    System.out.println(username + " está activo");
                } else {
                    // Procesar otros mensajes
                    handleMessage(request);
                }
            }
        }
        
        @Override
        public void onError(Throwable t) {
            System.err.println("Error con " + username + ": " + t.getMessage());
        }
        
        @Override
        public void onCompleted() {
            System.out.println(username + " se desconectó");
            responseObserver.onCompleted();
        }
        };
    }
}
/*
 * 
 * public class GreetingServiceImpl extends
 * GreetingServiceGrpc.GreetingServiceImplBase {
 * 
 * @Override
 * public void greeting(GreetingServiceOuterClass.HelloRequest request,
 * StreamObserver<GreetingServiceOuterClass.HelloResponse> responseObserver) {
 * // HelloRequest has toString auto-generated.
 * System.out.println(request);
 * try {
 * sleep(6000);
 * }
 * catch(Exception e){
 * System.out.println("pijita");
 * }
 * // You must use a builder to construct a new Protobuffer object
 * GreetingServiceOuterClass.HelloResponse response =
 * GreetingServiceOuterClass.HelloResponse.newBuilder()
 * .setGreeting("Hello there, " + request.getName())
 * .build();
 * 
 * // Use responseObserver to send a single response back
 * responseObserver.onNext(response);
 * 
 * // When you are done, you must call onCompleted.
 * responseObserver.onCompleted();
 * }
 * }
 * 
 * public class ChatServiceImpl extends ChatServiceGrpc.ChatServiceImplBase {
   public ChatServiceImpl() {
   }

   public void connect(StreamObserver<ChatServiceOuterClass.ConnectRequest> var1, StreamObserver<ChatServiceOuterClass.ConnectResponse> var2) {
      throw new Error("Unresolved compilation problem: \n\tThe method connect(StreamObserver<ChatServiceOuterClass.ConnectRequest>, StreamObserver<ChatServiceOuterClass.ConnectResponse>) of type ChatServiceImpl must override or implement a supertype method\n");
   }
}

 */