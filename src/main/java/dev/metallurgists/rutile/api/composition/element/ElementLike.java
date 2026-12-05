package dev.metallurgists.rutile.api.composition.element;

public interface ElementLike {
    Element asElement();

    default ElementStack asStack() {
        Element element = asElement();
        return new ElementStack(element, 1, element.getMass(), element.getOxidation(), element.getIsotopes());
    }

    default ElementStack asStack(int amount) {
        Element element = asElement();
        return new ElementStack(element, amount, element.getMass(), element.getOxidation(), element.getIsotopes());
    }

    default ElementStack asStack(double mass, int amount) {
        Element element = asElement();
        return new ElementStack(element, amount, mass, element.getOxidation(), element.getIsotopes());
    }
}
