package jquanta.physics.structures;

import org.djunits.quantity.Area;
import org.djunits.quantity.Pressure;

/// A flat roof, and the snow that it can carry, on top of its own weight.
///
/// @param area     how large it is
/// @param rule     the snow that it must carry, by the rules of its country
/// @param strength the snow that it could really carry
public record Roof(Area area, Pressure rule, Pressure strength) {

    /// The roof of the trade hall in Katowice, in Poland, that fell on 28 January 2006. It was 97.360 by 102.875 meters. The rule
    /// and the strength are from [Maciej Gwóźdź](https://old.map.piib.org.pl/uploads/pliki/materiały szkoleniowe/2018/7Gwóźdź
    /// M_Udział b sądowych i rzecz w rozpoznaniu.pdf), in Polish. He calculated the strength after the disaster.
    public static final Roof KATOWICE = new Roof(new Area(97.360 * 102.875, Area.Unit.m2), new Pressure(560, Pressure.Unit.Pa),
            new Pressure(300, Pressure.Unit.Pa));
}
