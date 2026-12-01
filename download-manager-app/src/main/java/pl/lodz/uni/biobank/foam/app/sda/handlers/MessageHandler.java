package pl.lodz.uni.biobank.foam.app.sda.handlers;


public interface MessageHandler {
    void setNext(MessageHandler handler);

    void handle(CegaMessageType type, String message);


}
