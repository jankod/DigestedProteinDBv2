package hr.ja.bio.task;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
@Retention(RetentionPolicy.RUNTIME)
// Marker annotation for UI labels on task parameters
// samo na filed poljima

public @interface UIlabel {

    String name();

    String description() default "";

}
