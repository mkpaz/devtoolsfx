package devtoolsfx.connector;

import java.util.Collections;
import java.util.List;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * Contains the highlighting visual parameters.
 */
@NullMarked
public final class Highlight {

    public static abstract class AbstractHighlight {
        private final String stroke;
        private final String strokeType;
        private final List<Double> strokeDashArray;
        private final double strokeDashOffset;
        private final String strokeLineCap;
        private final String strokeLineJoin;
        private final double strokeMiterLimit;
        private final double strokeWidth;
        private final double opacity;

        private AbstractHighlight(@Nullable String stroke, String strokeType, List<Double> strokeDashArray,
                double strokeDashOffset, String strokeLineCap, String strokeLineJoin, double strokeMiterLimit,
                double strokeWidth, double opacity) {
            this.stroke = stroke;
            this.strokeType = strokeType;
            this.strokeDashArray = strokeDashArray;
            this.strokeDashOffset = strokeDashOffset;
            this.strokeLineCap = strokeLineCap;
            this.strokeLineJoin = strokeLineJoin;
            this.strokeMiterLimit = strokeMiterLimit;
            this.strokeWidth = strokeWidth;
            this.opacity = opacity;
        }

        public String getStroke() {
            return stroke;
        }

        public String getStrokeType() {
            return strokeType;
        }

        public List<Double> getStrokeDashArray() {
            return strokeDashArray;
        }

        public double getStrokeDashOffset() {
            return strokeDashOffset;
        }

        public String getStrokeLineCap() {
            return strokeLineCap;
        }

        public String getStrokeLineJoin() {
            return strokeLineJoin;
        }

        public double getStrokeMiterLimit() {
            return strokeMiterLimit;
        }

        public double getStrokeWidth() {
            return strokeWidth;
        }

        public double getOpacity() {
            return opacity;
        }

        protected String fieldsToString() {
            return "stroke=" + stroke +
                   ", strokeType=" + strokeType +
                   ", strokeDashArray=" + strokeDashArray +
                   ", strokeDashOffset=" + strokeDashOffset +
                   ", strokeLineCap=" + strokeLineCap +
                   ", strokeLineJoin=" + strokeLineJoin +
                   ", strokeMiterLimit=" + strokeMiterLimit +
                   ", strokeWidth=" + strokeWidth +
                   ", opacity=" + opacity;
        }
    }

    public static abstract class AbstractBuilder<T extends AbstractBuilder<T>> {
        protected String stroke;
        protected String strokeType = "CENTERED";
        protected List<Double> strokeDashArray = Collections.emptyList();
        protected double strokeDashOffset = 0.0;
        protected String strokeLineCap = "SQUARE";
        protected String strokeLineJoin = "MITER";
        protected double strokeMiterLimit = 10.0;
        protected double strokeWidth = 1.0;
        protected double opacity = 1.0;

        private AbstractBuilder() {

        }

        public T stroke(@Nullable String stroke) {
            this.stroke = stroke;
            return (T) this;
        }

        public T strokeType(String strokeType) {
            this.strokeType = strokeType;
            return (T) this;
        }

        public T strokeDashArray(List<Double> strokeDashArray) {
            this.strokeDashArray = List.copyOf(strokeDashArray);
            return (T) this;
        }

        public T strokeDashOffset(double strokeDashOffset) {
            this.strokeDashOffset = strokeDashOffset;
            return (T) this;
        }

        public T strokeLineCap(String strokeLineCap) {
            this.strokeLineCap = strokeLineCap;
            return (T) this;
        }

        public T strokeLineJoin(String strokeLineJoin) {
            this.strokeLineJoin = strokeLineJoin;
            return (T) this;
        }

        public T strokeMiterLimit(double strokeMiterLimit) {
            this.strokeMiterLimit = strokeMiterLimit;
            return (T) this;
        }

        public T strokeWidth(double strokeWidth) {
            this.strokeWidth = strokeWidth;
            return (T) this;
        }

        public T opacity(double opacity) {
            this.opacity = opacity;
            return (T) this;
        }

        public abstract AbstractHighlight build();
    }

    public static final class BoundsHighlight extends AbstractHighlight {

        public static BoundsBuilder builder() {
            return new BoundsBuilder();
        }

        private final String fill;

        private BoundsHighlight(@Nullable String fill, @Nullable String stroke, String strokeType,
                List<Double> strokeDashArray, double strokeDashOffset, String strokeLineCap, String strokeLineJoin,
                double strokeMiterLimit, double strokeWidth, double opacity) {
            super(stroke, strokeType, strokeDashArray, strokeDashOffset, strokeLineCap, strokeLineJoin,
                    strokeMiterLimit, strokeWidth, opacity);
            this.fill = fill;
        }

        public String getFill() {
            return fill;
        }

        @Override
        public String toString() {
            return "BoundsHighlight{fill=" + fill + ", " + fieldsToString() + "}";
        }
    }

    public static final class BoundsBuilder extends AbstractBuilder<BoundsBuilder> {
        private String fill;

        private BoundsBuilder() {
            // empty
        }

        public BoundsBuilder fill(@Nullable String fill) {
            this.fill = fill;
            return this;
        }

        @Override
        public BoundsHighlight build() {
            return new BoundsHighlight(fill, stroke, strokeType, strokeDashArray, strokeDashOffset, strokeLineCap,
                    strokeLineJoin, strokeMiterLimit, strokeWidth, opacity);
        }
    }

    public static final class BaselineHighlight extends AbstractHighlight {

        public static BaselineBuilder builder() {
            return new BaselineBuilder();
        }

        private BaselineHighlight(String stroke, String strokeType, List<Double> strokeDashArray,
                double strokeDashOffset, String strokeLineCap, String strokeLineJoin,
                double strokeMiterLimit, double strokeWidth, double opacity) {
            super(stroke, strokeType, strokeDashArray, strokeDashOffset, strokeLineCap, strokeLineJoin,
                    strokeMiterLimit, strokeWidth, opacity);
        }

        @Override
        public String toString() {
            return "BaselineHighlight{" + fieldsToString() + "}";
        }
    }

    public static final class BaselineBuilder extends AbstractBuilder<BaselineBuilder> {

        private BaselineBuilder() {
            // empty
        }

        @Override
        public BaselineHighlight build() {
            if (stroke == null) {
                throw new IllegalStateException("Stroke must be set for BaselineHighlight");
            }
            return new BaselineHighlight(stroke, strokeType, strokeDashArray, strokeDashOffset, strokeLineCap,
                    strokeLineJoin, strokeMiterLimit, strokeWidth, opacity);
        }

        @Override
        public BaselineBuilder stroke(String stroke) { // not nullable
            this.stroke = stroke;
            return this;
        }
    }

    public static Highlight defaults() {
        var layoutBounds = BoundsHighlight.builder()
                .fill("#FFFF00")
                .opacity(0.5)
                .build();
        var boundsInParent = BoundsHighlight.builder()
                .stroke("#00FF00")
                .strokeType("INSIDE")
                .opacity(0.8)
                .strokeDashArray(List.of(3.0, 3.0))
                .build();

        var baseline = BaselineHighlight.builder()
                .stroke("#FF0000")
                .opacity(0.75)
                .build();
        return new Highlight(layoutBounds, boundsInParent, baseline);
    }

    private final BoundsHighlight layoutBounds;
    private final BoundsHighlight boundsInParent;
    private final BaselineHighlight baseline;

    public Highlight(BoundsHighlight layoutBounds, BoundsHighlight boundsInParent, BaselineHighlight baseline) {
        this.layoutBounds = layoutBounds;
        this.boundsInParent = boundsInParent;
        this.baseline = baseline;
    }

    public BoundsHighlight getLayoutBounds() {
        return layoutBounds;
    }

    public BoundsHighlight getBoundsInParent() {
        return boundsInParent;
    }

    public BaselineHighlight getBaseline() {
        return baseline;
    }
}
