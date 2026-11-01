import com.sun.jdi.Bootstrap;
import com.sun.jdi.ObjectReference;
import com.sun.jdi.ReferenceType;
import com.sun.jdi.StringReference;
import com.sun.jdi.Value;
import com.sun.jdi.VirtualMachine;
import com.sun.jdi.connect.AttachingConnector;
import com.sun.jdi.connect.Connector;
import java.util.Map;

public class LogoRuntimeProbe {
    private static Value field(ObjectReference object, String name) {
        return object.getValue(object.referenceType().fieldByName(name));
    }

    private static int integer(ObjectReference object, String name) {
        return Integer.parseInt(field(object, name).toString());
    }

    public static void main(String[] arguments) throws Exception {
        AttachingConnector connector = Bootstrap.virtualMachineManager().attachingConnectors()
            .stream().filter(candidate -> candidate.name().endsWith("SocketAttach"))
            .findFirst().orElseThrow();
        Map<String, Connector.Argument> options = connector.defaultArguments();
        options.get("hostname").setValue("localhost");
        options.get("port").setValue(arguments[0]);
        VirtualMachine machine = connector.attach(options);
        try {
            machine.suspend();
            int matched = 0;
            for (ReferenceType type : machine.classesByName("android.widget.ImageView")) {
                for (ObjectReference view : type.instances(1000)) {
                    if (field(view, "mAttachInfo") == null) {
                        continue;
                    }
                    Value tag = field(view, "mTag");
                    if (!(tag instanceof StringReference)
                            || !((StringReference) tag).value().equals("logoView")) {
                        continue;
                    }
                    ObjectReference resources = (ObjectReference) field(view, "mResources");
                    ObjectReference implementation = (ObjectReference) field(resources, "mResourcesImpl");
                    ObjectReference metrics = (ObjectReference) field(implementation, "mMetrics");
                    float density = Float.parseFloat(field(metrics, "density").toString());
                    int left = integer(view, "mLeft");
                    int top = integer(view, "mTop");
                    int width = integer(view, "mRight") - left;
                    int height = integer(view, "mBottom") - top;
                    int visibility = integer(view, "mViewFlags") & 0x0c;
                    if (Math.abs(width - 21 * density) > 1
                            || Math.abs(height - 21 * density) > 1 || visibility != 0) {
                        throw new AssertionError("Incorrect logo size or visibility");
                    }
                    System.out.printf("PASS logoView id=%d parentBounds=[%d,%d,%d,%d] density=%.3f sizePx=%dx%d sizeDp=%.3fx%.3f visibility=%d%n",
                        view.uniqueID(), left, top, left + width, top + height,
                        density, width, height, width / density, height / density, visibility);
                    matched++;
                }
            }
            if (matched == 0) {
                throw new AssertionError("No SDK logoView found in running sample");
            }
        } finally {
            machine.resume();
            machine.dispose();
        }
    }
}
