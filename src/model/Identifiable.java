package model;

/** Entity yang memiliki kunci utama bertipe String (mis. PLG001). */
public interface Identifiable {
    String getId();

    void setId(String id);
}
