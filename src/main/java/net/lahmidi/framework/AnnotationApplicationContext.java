package net.lahmidi.framework;

import net.lahmidi.framework.annotations.Autowired;
import net.lahmidi.framework.annotations.Component;

import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AnnotationApplicationContext implements ApplicationContext {

    private Map<String, Object> beans = new HashMap<>();

    public AnnotationApplicationContext(String packageName) throws Exception {
        // 1. Scanner le package pour trouver les classes @Component
        List<Class<?>> components = scanComponents(packageName);

        // 2. Première passe : instanciation via constructeur sans argument
        for (Class<?> clazz : components) {
            String name = getBeanName(clazz);
            try {
                Object instance = clazz.getDeclaredConstructor().newInstance();
                beans.put(name, instance);
            } catch (NoSuchMethodException e) {
                // sera traité dans la 2ème passe (injection constructeur)
            }
        }

        // 3. Deuxième passe : instanciation via constructeur @Autowired
        for (Class<?> clazz : components) {
            String name = getBeanName(clazz);
            if (beans.containsKey(name)) continue;
            for (Constructor<?> constructor : clazz.getConstructors()) {
                if (constructor.isAnnotationPresent(Autowired.class)) {
                    Object[] args = resolveParameters(constructor.getParameterTypes());
                    beans.put(name, constructor.newInstance(args));
                    break;
                }
            }
        }

        // 4. Injection via les attributs @Autowired (Field)
        for (Object bean : beans.values()) {
            for (Field field : bean.getClass().getDeclaredFields()) {
                if (field.isAnnotationPresent(Autowired.class)) {
                    field.setAccessible(true);
                    Object dep = resolveBean(field.getType(), field.getName());
                    field.set(bean, dep);
                }
            }
        }

        // 5. Injection via les setters @Autowired
        for (Object bean : beans.values()) {
            for (Method method : bean.getClass().getMethods()) {
                if (method.isAnnotationPresent(Autowired.class) && method.getName().startsWith("set")) {
                    Object[] args = resolveParameters(method.getParameterTypes());
                    method.invoke(bean, args);
                }
            }
        }
    }

    private List<Class<?>> scanComponents(String packageName) throws Exception {
        List<Class<?>> result = new ArrayList<>();
        String path = packageName.replace('.', '/');
        URL url = Thread.currentThread().getContextClassLoader().getResource(path);
        if (url == null) return result;
        scanDir(new File(url.getFile()), packageName, result);
        return result;
    }

    private void scanDir(File dir, String packageName, List<Class<?>> result) throws Exception {
        if (dir.listFiles() == null) return;
        for (File file : dir.listFiles()) {
            if (file.isDirectory()) {
                scanDir(file, packageName + "." + file.getName(), result);
            } else if (file.getName().endsWith(".class")) {
                String className = packageName + "." + file.getName().replace(".class", "");
                Class<?> clazz = Class.forName(className);
                if (clazz.isAnnotationPresent(Component.class)) {
                    result.add(clazz);
                }
            }
        }
    }

    private String getBeanName(Class<?> clazz) {
        String name = clazz.getAnnotation(Component.class).value();
        if (name.isEmpty()) {
            name = clazz.getSimpleName().substring(0, 1).toLowerCase()
                 + clazz.getSimpleName().substring(1);
        }
        return name;
    }

    private Object resolveBean(Class<?> type, String hint) {
        // Chercher par nom d'abord
        Object byName = beans.get(hint);
        if (byName != null && type.isAssignableFrom(byName.getClass())) return byName;
        // Sinon chercher par type
        for (Object bean : beans.values()) {
            if (type.isAssignableFrom(bean.getClass())) return bean;
        }
        return null;
    }

    private Object[] resolveParameters(Class<?>[] types) {
        Object[] args = new Object[types.length];
        for (int i = 0; i < types.length; i++) {
            args[i] = resolveBean(types[i], null);
        }
        return args;
    }

    @Override
    public Object getBean(String name) {
        return beans.get(name);
    }

    @Override
    public <T> T getBean(Class<T> type) {
        for (Object bean : beans.values()) {
            if (type.isAssignableFrom(bean.getClass()))
                return type.cast(bean);
        }
        return null;
    }
}
