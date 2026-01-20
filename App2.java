package org.example;

import java.lang.reflect.Array;
import java.lang.reflect.Field;

class Address {
    String city;
    String street;
}

class Person {
    int name = 111;
    String surname = "Hello";
    int[] phones = new int[]{123456789, 987654321};
    Address address;

}

public class App2 {
    public static void main(String[] args) throws IllegalAccessException {
        Person person = new Person();
        person.address = new Address();
        person.address.city = "Odessa";
        person.address.street = "Harshina";

        System.out.println(serializeObj(person));

    }

    private static String serializeObj(Object obj) throws IllegalAccessException {
        Field[] fields = obj.getClass().getDeclaredFields();
        StringBuilder sb = new StringBuilder();

        sb.append('{');

        for (int i = 0; i < fields.length; i++) {
            Field f = fields[i];
            f.setAccessible(true);
            Object fValue = f.get(obj);

            if (f.getType().isArray()) {
                sb.append('"')
                        .append(f.getName())
                        .append('"')
                        .append(':');
                sb.append('[');
                for (int j = 0; j < Array.getLength(fValue); j++) {
                    Object element = Array.get(fValue, j);
                    if (element instanceof String) {
                        sb.append('"')
                                .append(element)
                                .append('"');
                    } else {
                        sb.append(element);
                    }
                    if (j < Array.getLength(fValue) - 1) sb.append(',');
                }
                sb.append(']');

            } else if (f.getType().isPrimitive() || f.getType() == String.class) {
                sb.append('"')
                        .append(f.getName())
                        .append('"')
                        .append(": ");
                if (f.getType().isPrimitive()) {
                    sb.append(fValue);
                } else {
                    sb.append('"')
                            .append(fValue)
                            .append('"');
                }
            } else {
                sb.append('"').append(f.getName()).append('"').append(':');

                if (fValue != null) {
                    sb.append(serializeObj(fValue));
                } else {
                    sb.append("null");
                }

            }
            if (i < fields.length - 1) sb.append(',');
        }
        sb.append('}');
        return sb.toString();
    }
}
