package xxl.core.observer;

import java.io.Serializable;

/** Observer interface. */
public interface Observer extends Serializable {
    /**
     * Updates the observer.
     */
    void update();
}
