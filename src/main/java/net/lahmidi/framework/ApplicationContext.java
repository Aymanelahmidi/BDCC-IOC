package net.lahmidi.framework;

public interface ApplicationContext {
    Object getBean(String name);
    <T> T getBean(Class<T> type);
}
