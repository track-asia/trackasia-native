import com.sun.jdi.Bootstrap;
import com.sun.jdi.ObjectReference;
import com.sun.jdi.ReferenceType;
import com.sun.jdi.StringReference;
import com.sun.jdi.Value;
import com.sun.jdi.VirtualMachine;
import com.sun.jdi.connect.AttachingConnector;
import com.sun.jdi.connect.Connector;
import java.util.Map;

public class OrnamentRuntimeProbe {
    private static Value field(ObjectReference object, String name) {
        return object.getValue(object.referenceType().fieldByName(name));
    }

    private static int integer(ObjectReference object, String name) {
        return Integer.parseInt(field(object, name).toString());
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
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
            int logos = 0;
            int attributions = 0;
            for (ReferenceType type : machine.classesByName("android.widget.ImageView")) {
                for (ObjectReference view : type.instances(1000)) {
                    if (field(view, "mAttachInfo") == null) {
                        continue;
                    }
                    Value tag = field(view, "mTag");
                    if (!(tag instanceof StringReference)) {
                        continue;
                    }
                    String name = ((StringReference) tag).value();
                    if (!name.equals("logoView") && !name.equals("attrView")) {
                        continue;
                    }
                    ObjectReference resources = (ObjectReference) field(view, "mResources");
                    ObjectReference implementation = (ObjectReference) field(resources, "mResourcesImpl");
                    ObjectReference metrics = (ObjectReference) field(implementation, "mMetrics");
                    float density = Float.parseFloat(field(metrics, "density").toString());
                    ObjectReference parent = (ObjectReference) field(view, "mParent");
                    ObjectReference params = (ObjectReference) field(view, "mLayoutParams");
                    int left = integer(view, "mLeft");
                    int top = integer(view, "mTop");
                    int right = integer(view, "mRight");
                    int bottom = integer(view, "mBottom");
                    int parentWidth = integer(parent, "mRight") - integer(parent, "mLeft");
                    int parentHeight = integer(parent, "mBottom") - integer(parent, "mTop");
                    int gravity = integer(params, "gravity");
                    require((integer(view, "mViewFlags") & 0x0c) == 0, name + " must be visible");
                    if (name.equals("attrView")) {
                        require(gravity == 8388693, "Attribution must use BOTTOM | END");
                        int margin = (int) (4 * density);
                        require(integer(params, "rightMargin") == margin, "Expected 4dp right margin");
                        require(integer(params, "bottomMargin") == margin, "Expected 4dp bottom margin");
                        require(parentWidth - right == margin, "Attribution must align to right edge");
                        require(parentHeight - bottom == margin, "Attribution must align to bottom edge");
                        attributions++;
                    } else {
                        require(gravity == 8388691, "Logo must remain BOTTOM | START");
                        require(Math.abs(right - left - 21 * density) <= 1, "Logo must remain 21dp wide");
                        require(Math.abs(bottom - top - 21 * density) <= 1, "Logo must remain 21dp high");
                        logos++;
                    }
                    System.out.printf("PASS %s bounds=[%d,%d,%d,%d] parent=%dx%d gravity=%d density=%.3f sizeDp=%.3fx%.3f edgeGapsPx=right:%d,bottom:%d%n",
                        name, left, top, right, bottom, parentWidth, parentHeight, gravity,
                        density, (right - left) / density, (bottom - top) / density,
                        parentWidth - right, parentHeight - bottom);
                }
            }
            require(logos > 0 && attributions > 0, "Both SDK ornaments must be attached");
        } finally {
            machine.resume();
            machine.dispose();
        }
    }
}
