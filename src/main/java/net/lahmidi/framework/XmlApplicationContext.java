package net.lahmidi.framework;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.Unmarshaller;
import net.lahmidi.framework.xml.BeanDefinition;
import net.lahmidi.framework.xml.BeanProperty;
import net.lahmidi.framework.xml.Beans;

import java.io.InputStream;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

public class XmlApplicationContext implements ApplicationContext {

    private Map<String, Object> beans = new HashMap<>();

    public XmlApplicationContext(String xmlFile) throws Exception {
        // 1. Parser le fichier XML avec JAXB
        JAXBContext jaxbContext = JAXBContext.newInstance(Beans.class);
        Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();
        InputStream is = getClass().getClassLoader().getResourceAsStream(xmlFile);
        Beans config = (Beans) unmarshaller.unmarshal(is);

        // 2. Instancier tous les beans
        for (BeanDefinition bd : config.getBeanList()) {
            Class<?> clazz = Class.forName(bd.getClassName());
            Object instance = clazz.getDeclaredConstructor().newInstance();
            beans.put(bd.getId(), instance);
        }

        // 3. Injection des dépendances via les setters
        for (BeanDefinition bd : config.getBeanList()) {
            if (bd.getProperties() == null) continue;
            Object bean = beans.get(bd.getId());
            for (BeanProperty prop : bd.getProperties()) {
                Object dep = beans.get(prop.getRef());
                String setterName = "set"
                        + prop.getName().substring(0, 1).toUpperCase()
                        + prop.getName().substring(1);
                for (Method m : bean.getClass().getMethods()) {
                    if (m.getName().equals(setterName)) {
                        m.invoke(bean, dep);
                        break;
                    }
                }
            }
        }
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
