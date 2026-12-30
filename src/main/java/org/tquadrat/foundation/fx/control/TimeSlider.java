/*
 * ============================================================================
 *  Copyright © 2002-2026 by Thomas Thrien.
 *  All Rights Reserved.
 * ============================================================================
 *  Licensed to the public under the agreements of the GNU Lesser General Public
 *  License, version 3.0 (the "License"). You may obtain a copy of the License at
 *
 *       http://www.gnu.org/licenses/lgpl.html
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 *  WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
 *  License for the specific language governing permissions and limitations
 *  under the License.
 */

package org.tquadrat.foundation.fx.control;

import static java.lang.Boolean.FALSE;
import static java.util.Locale.ROOT;
import static javafx.beans.binding.Bindings.createObjectBinding;
import static org.apiguardian.api.API.Status.INTERNAL;
import static org.apiguardian.api.API.Status.STABLE;
import static org.tquadrat.foundation.fx.control.RangeSlider.StyleableProperties.SNAP_TO_TICKS;
import static org.tquadrat.foundation.fx.control.TimeSlider.StyleableProperties.GRANULARITY;
import static org.tquadrat.foundation.fx.control.TimeSlider.StyleableProperties.TIME_ZONE;
import static org.tquadrat.foundation.lang.Objects.mapFromNull;
import static org.tquadrat.foundation.lang.Objects.requireNonNullArgument;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;

import org.apiguardian.api.API;
import org.tquadrat.foundation.annotation.ClassVersion;
import org.tquadrat.foundation.annotation.UtilityClass;
import org.tquadrat.foundation.exception.PrivateConstructorForStaticClassCalledError;
import org.tquadrat.foundation.fx.control.skin.TimeSliderSkin;
import org.tquadrat.foundation.fx.css.TimeZoneConverter;
import org.tquadrat.foundation.fx.internal.FoundationFXControl;
import org.tquadrat.foundation.lang.Objects;
import javafx.beans.binding.ObjectBinding;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.Property;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.css.CssMetaData;
import javafx.css.ParsedValue;
import javafx.css.SimpleStyleableBooleanProperty;
import javafx.css.SimpleStyleableObjectProperty;
import javafx.css.StyleConverter;
import javafx.css.Styleable;
import javafx.css.StyleableBooleanProperty;
import javafx.css.StyleableObjectProperty;
import javafx.css.StyleableProperty;
import javafx.css.converter.BooleanConverter;
import javafx.scene.control.Skin;
import javafx.scene.text.Font;

/**
 *  <p>{@summary A {@class} is basically a
 *  {@link RangeSlider}
 *  for the input of times and durations.}</p>
 *  <p>In fact, this implementation wraps a {@code RangeSlider} instance that
 *  is configured in a special way.</p>
 *
 *  @author Thomas Thrien - thomas.thrien@tquadrat.org
 *  @version $Id: TimeSlider.java 1362 2026-12-27 10:22:01Z tquadrat $
 *  @since 0.4.6
 *
 *  @UMLGraph.link
 */
@SuppressWarnings( {"ClassWithTooManyMethods", "ClassWithTooManyConstructors", "ClassWithTooManyFields"} )
@ClassVersion( sourceVersion = "$Id: TimeSlider.java 1362 2026-12-27 10:22:01Z tquadrat $" )
@API( status = STABLE, since = "0.4.6" )
public final class TimeSlider extends FoundationFXControl
{
        /*---------------*\
    ====** Inner Classes **====================================================
        \*---------------*/
    /**
     *  <p>{@summary The granularity for the
     *  {@link TimeSlider}.}</p>
     *
     *  @author Thomas Thrien - thomas.thrien@tquadrat.org
     *  @version $Id: TimeSlider.java 1362 2026-12-27 10:22:01Z tquadrat $
     *  @since 0.4.6
     */
    @ClassVersion( sourceVersion = "$Id: TimeSlider.java 1362 2026-12-27 10:22:01Z tquadrat $" )
    @API( status = STABLE, since = "0.4.6" )
    public static enum Granularity
    {
            /*------------------*\
        ====** Enum Declaration **=============================================
            \*------------------*/
        /**
         *  <p>{@summary Only full hours can be selected.}</p>
         */
        ONE_HOUR( -1 ),

        /**
         *  <p>{@summary Half hour steps are possible.}</p>
         */
        HALF_HOUR( 1 ),

        /**
         *  <p>{@summary 20 minutes steps can be selected.}</p>
         */
        TWENTY_MINUTES( 2 ),

        /**
         *  <p>{@summary Quarter hour steps are possible.}</p>
         */
        QUARTER_HOUR( 3 ),

        /**
         *  <p>{@summary 10 minutes steps can be selected.}</p>
         */
        TEN_MINUTES( 5 ),

        /**
         *  <p>{@summary 5 minutes steps can be selected.}</p>
         */
        FIVE_MINUTES( 11 ),

        /**
         *  <p>{@summary One minute steps can be selected.}</p>
         */
        ONE_MINUTE( 59 );

            /*------------*\
        ====** Attributes **===================================================
            \*------------*/
        /**
         *  <p>{@summary The minor tick count for this granularity.}</p>
         */
        private final int m_MinorTickCount;

            /*--------------*\
        ====** Constructors **=================================================
            \*--------------*/
        /**
         *  <p>{@summary {@constructor}}</p>
         *
         *  @param  tickCount   The minor tick count for this granularity.
         */
        private Granularity( final int tickCount )
        {
            m_MinorTickCount = tickCount;
        }   //  Granularity()

            /*---------*\
        ====** Methods **======================================================
            \*---------*/
        /**
         *  <p>{@summary Returns the minor tick count for this
         *  granularity.}</p>
         *
         *  @return The tick count.
         */
        public final int getMinorTickCount() { return m_MinorTickCount; }
    }
    //  enum Granularity

    /**
     *  <p>{@summary An implementation of
     *  {@link javafx.css.StyleConverter}
     *  for the
     *  {@link Granularity}.}</p>
     *
     *  @author Thomas Thrien - thomas.thrien@tquadrat.org
     *  @version $Id: TimeSlider.java 1362 2026-12-27 10:22:01Z tquadrat $
     *  @since 0.4.6
     *
     *  @UMLGraph.link
     */
    @ClassVersion( sourceVersion = "$Id: TimeSlider.java 1362 2026-12-27 10:22:01Z tquadrat $" )
    @API( status = INTERNAL, since = "0.4.6" )
    private static final class GranularityConverter extends StyleConverter<String,Granularity>
    {
            /*--------------*\
        ====** Constructors **=================================================
            \*--------------*/
        /**
         *  <p>{@summary {@constructor}}</p>
         */
        public GranularityConverter() { /* Just exists */ }

            /*---------*\
        ====** Methods **======================================================
            \*---------*/
        /**
         *  {@inheritDoc}
         */
        @Override
        public final Granularity convert( final ParsedValue<String,Granularity> value, final Font font )
        {
            Granularity retValue;
            try
            {
                retValue = Granularity.valueOf( value.getValue().toUpperCase( ROOT ) );
            }
            catch( final IllegalArgumentException ignored )
            {
                retValue = Granularity.QUARTER_HOUR;
            }

            //---* Done *------------------------------------------------------
            return retValue;
        }   //  convert()

        /**
         *  {@inheritDoc}
         */
        @Override
        public final String toString() { return "GranularityConverter";  }
    }
    //  class GranularityConverter

    /**
     *  <p>{@summary The styleable properties for
     *  {@link TimeSlider}.}</p>
     *
     *  @author Thomas Thrien - thomas.thrien@tquadrat.org
     *  @version $Id: TimeSlider.java 1362 2026-12-27 10:22:01Z tquadrat $
     *  @since 0.4.6
     */
    @SuppressWarnings( {"ProtectedInnerClass", "InnerClassTooDeeplyNested", "AnonymousInnerClass"} )
    @UtilityClass
    @ClassVersion( sourceVersion = "$Id: TimeSlider.java 1362 2026-12-27 10:22:01Z tquadrat $" )
    @API( status = STABLE, since = "0.4.6" )
    protected static final class StyleableProperties
    {
            /*------------------------*\
        ====** Static Initialisations **=======================================
            \*------------------------*/
        /**
         *  <p>{@summary The CSS attribute for {@code GRANULARITY}.}</p>
         *
         *  @see #granularityProperty()
         */
        public static final CssMetaData<TimeSlider,Granularity> GRANULARITY = new CssMetaData<>( "-fx-granularity", new GranularityConverter(), Granularity.QUARTER_HOUR )
        {
            /**
             *  {@inheritDoc}
             */
            @Override
            public final StyleableProperty<Granularity> getStyleableProperty( final TimeSlider styleable ) { return styleable.m_GranularityProperty; }

            /**
             *  {@inheritDoc}
             */
            @Override
            public final boolean isSettable( final TimeSlider styleable ) { return !styleable.m_GranularityProperty.isBound(); }
        };

        /**
         *  <p>{@summary The CSS attribute for {@code SNAP_TO_TICKS}.}</p>
         *
         *  @see #snapToTicksProperty()
         */
        public static final CssMetaData<TimeSlider,Boolean> SNAP_TO_TICKS = new CssMetaData<>( "-fx-snap-to-ticks", BooleanConverter.getInstance(), FALSE )
        {
            /**
             *  {@inheritDoc}
             */
            @Override
            public final StyleableProperty<Boolean> getStyleableProperty( final TimeSlider styleable ) { return styleable.m_SnapToTicksProperty; }

            /**
             *  {@inheritDoc}
             */
            @Override
            public final boolean isSettable( final TimeSlider styleable ) { return !styleable.m_SnapToTicksProperty.isBound(); }
        };

        /**
         *  <p>{@summary The CSS attribute for the {@code TIME_ZONE}.}</p>
         *
         *  @see #timeZoneProperty()
         */
        public static final CssMetaData<TimeSlider,ZoneId> TIME_ZONE = new CssMetaData<>( "-fx-timezone", TimeZoneConverter.getInstance(), ZoneId.systemDefault() )
        {
            /**
             *  {@inheritDoc}
             */
            @Override
            public final StyleableProperty<ZoneId> getStyleableProperty( final TimeSlider styleable ) { return styleable.m_TimeZoneProperty; }

            /**
             *  {@inheritDoc}
             */
            @Override
            public final boolean isSettable( final TimeSlider styleable ) { return !styleable.m_TimeZoneProperty.isBound(); }
        };

        /**
         *  <p>{@summary The CSS attributes for
         *  {@link TimeSlider}.}</p>
         */
        @SuppressWarnings( {"StaticCollection", "FieldNamingConvention"} )
        public static final List<CssMetaData<? extends Styleable, ?>> STYLEABLES = List.of( GRANULARITY, SNAP_TO_TICKS, TIME_ZONE );

            /*--------------*\
        ====** Constructors **=================================================
            \*--------------*/
        /**
         *  <p>{@summary {@noInstance}}</p>
         */
        private StyleableProperties() { throw new PrivateConstructorForStaticClassCalledError( RangeSlider.StyleableProperties.class ); }
    }
    //  class StyleableProperties

        /*------------*\
    ====** Attributes **=======================================================
        \*------------*/
    /**
     *  <p>{@summary The property for the day for that the times should be
     *  set.} The value for this property may not be {@null}.</p>
     */
    @SuppressWarnings( "AnonymousInnerClass" )
    private final ObjectProperty<LocalDate> m_DayProperty = new SimpleObjectProperty<>( this, "day", LocalDate.now() )
    {
        /**
         *  {@inheritDoc}
         */
        @Override
        public final void set( final LocalDate newValue )
        {
            super.set( requireNonNullArgument( newValue, "newValue" ) );
        }   //  set()
    };

    /**
     *  <p>{@summary The property that holds the duration of the time period
     *  between
     *  {@linkplain #getLowValue() low}
     *  and
     *  {@linkplain #getHighValue() high}.}</p>
     */
    @SuppressWarnings( "ThisEscapedInObjectConstruction" )
    private final ObjectProperty<Duration> m_DurationProperty = new SimpleObjectProperty<>( this, "duration" );

    /**
     *  <p>{@summary The property that holds the granularity for the
     *  {@code TimeSlider}.} The granularity determines the steps size for the
     *  time selection.</p>
     */
    @SuppressWarnings( "ThisEscapedInObjectConstruction" )
    private final StyleableObjectProperty<Granularity> m_GranularityProperty = new SimpleStyleableObjectProperty<>( GRANULARITY, this, "granularity", Granularity.QUARTER_HOUR );

    /**
     *  <p>{@summary The high value property.} It represents the current
     *  position of the high value thumb, and is within the allowable range as
     *  specified by the
     *  {@link #minDisplayProperty() min}
     *  and
     *  {@link #maxDisplayProperty() max}
     *  properties.</p>
     */
    @SuppressWarnings( "ThisEscapedInObjectConstruction" )
    private final ObjectProperty<OffsetTime> m_HighValueProperty = new SimpleObjectProperty<>( this, "highValue" );

    /**
     *  <p>{@summary The low value property.} It represents the current
     *  position of the low value thumb, and is within the allowable range as
     *  specified by the
     *  {@link #minDisplayProperty() min}
     *  and
     *  {@link #maxDisplayProperty() max}
     *  properties.</p>
     */
    @SuppressWarnings( "ThisEscapedInObjectConstruction" )
    private final ObjectProperty<OffsetTime> m_LowValueProperty = new SimpleObjectProperty<>(this, "lowValue" );

    /**
     *  <p>{@summary The property for the maximum displayed value of this
     *  {@class}.}</p>
     */
    @SuppressWarnings( "AnonymousInnerClass" )
    private final ObjectProperty<LocalTime> m_MaxDisplayProperty = new SimpleObjectProperty<>(this, "maxDisplay" )
    {
        /**
         *  {@inheritDoc}
         */
        @Override
        protected final void invalidated()
        {
            final var min = getMin();
            if( Objects.isNull( min ) || get().isBefore( min ) ) setMin( get() );
        }   //  invalidated()
    };

    /**
     *  <p>{@summary The property for the maximum value of this
     *  {@code TimeSlider}.}</p>
     *  <p>This property is fixed bound to the properties
     *  {@link #maxDisplayProperty()},
     *  {@link #dayProperty()}
     *  {@link #timeZoneProperty()}.</p>
     */
    @SuppressWarnings( "ThisEscapedInObjectConstruction" )
    private final ObjectProperty<ZonedDateTime> m_MaxValueProperty = new SimpleObjectProperty<>(this, "maxValue" );

    /**
     *  <p>{@summary The binding that updates the internal
     *  {@link #m_MaxValueProperty}.}</p>
     */
    private final ObjectBinding<ZonedDateTime> m_MaxValueBinding;

    /**
     *  <p>{@summary The property for the minimum displayed value of this
     *  {@code TimeSlider}.}</p>
     */
    @SuppressWarnings( "AnonymousInnerClass" )
    private final ObjectProperty<LocalTime> m_MinDisplayProperty = new SimpleObjectProperty<>( this, "minDisplay" )
    {
        /**
         *  {@inheritDoc}
         */
        @Override
        protected final void invalidated()
        {
            final var max = getMax();
            if( Objects.isNull( max ) || get().isAfter( max ) ) setMax( get() );
        }   //  invalidated()
    };

    /**
     *  <p>{@summary The property for the minimum value of this
     *  {@code TimeSlider}.}</p>
     *  <p>This property is fixed bound to the properties
     *  {@link #minDisplayProperty()},
     *  {@link #dayProperty()}
     *  {@link #timeZoneProperty()}.</p>
     */
    @SuppressWarnings( "ThisEscapedInObjectConstruction" )
    private final ObjectProperty<ZonedDateTime> m_MinValueProperty = new SimpleObjectProperty<>( this, "minValue" );

    /**
     *  <p>{@summary The binding that updates the internal
     *  {@link #m_MinValueProperty}.}</p>
     */
    private final ObjectBinding<ZonedDateTime> m_MinValueBinding;

    /**
     *  <p>{@summary The property for the flag that controls whether the thumbs
     *  will snap to the tick marks.}</p>
     */
    @SuppressWarnings( "ThisEscapedInObjectConstruction" )
    private final StyleableBooleanProperty m_SnapToTicksProperty = new SimpleStyleableBooleanProperty( SNAP_TO_TICKS, this, "snapToTicks", true );

    /**
     *  {@summary The property for the time zone that is used to calculate the
     *  offset for the times.}
     */
    @SuppressWarnings( "ThisEscapedInObjectConstruction" )
    private final StyleableObjectProperty<ZoneId> m_TimeZoneProperty = new SimpleStyleableObjectProperty<>( TIME_ZONE,this, "timeZone", ZoneId.systemDefault() );

        /*--------------*\
    ====** Constructors **=====================================================
        \*--------------*/
    /**
     *  <p>{@summary Creates a new instance of {@class} for the current day and
     *  the default time zone.} The time range will be set from 00:00 to
     *  23:59.</p>
     *  <p>Once created, the time zone  for the {@class} cannot be
     *  modified.</p>
     */
    public TimeSlider()
    {
        this( LocalDate.now() );
    }   //  TimeSlider()

    /**
     *  <p>{@summary Creates a new instance of {@class} for the given day and
     *  the default time zone.} The time range will be set from 00:00 to
     *  23:59.</p>
     *  <p>Once created, the time zone  for the {@class} cannot be
     *  modified.</p>
     *
     *  @param  day The day for the time slider.
     */
    public TimeSlider( final LocalDate day )
    {
        this( requireNonNullArgument( day, "day" ), ZoneId.systemDefault() );
    }   //  TimeSlider()

    /**
     *  <p>{@summary Creates a new instance of {@class} for the given day and
     *  the given time zone.} The time range will be set from 00:00 to
     *  23:59.</p>
     *  <p>Once created, the time zone  for the {@class} cannot be
     *  modified.</p>
     *
     *  @param  day The day for the time slider.
     *  @param  timeZone    The time zone.
     */
    public TimeSlider( final LocalDate day, final ZoneId timeZone )
    {
        this( requireNonNullArgument( day, "day" ), requireNonNullArgument( timeZone, "timeZone" ), LocalTime.MIN, LocalTime.MAX.withSecond( 0 ).withNano( 0 ) );
    }   //  TimeSlider()

    /**
     *  <p>{@summary Creates a new instance of {@class} for the current day and
     *  the default time zone.}</p>
     *  <p>Once created, the time zone  for the {@class} cannot be
     *  modified.</p>
     *
     *  @param  min The minimum displayed time for the slider.
     *  @param  max The maximum displayed time for the slider.
     *
     */
    public TimeSlider( final LocalTime min, final LocalTime max )
    {
        this( LocalDate.now(), ZoneId.systemDefault(), requireNonNullArgument( min, "min" ), requireNonNullArgument( max, "max" ) );
    }   //  TimeSlider()

    /**
     *  <p>{@summary Creates a new instance of {@class} for the given day and
     *  the default time zone.}</p>
     *  <p>Once created, the time zone  for the {@class} cannot be
     *  modified.</p>
     *
     *  @param  day The day for the time slider.
     *  @param  min The minimum displayed time for the slider.
     *  @param  max The maximum displayed time for the slider.
     *
     */
    public TimeSlider( final LocalDate day, final LocalTime min, final LocalTime max )
    {
        this( requireNonNullArgument( day, "day" ), ZoneId.systemDefault(), requireNonNullArgument( min, "min" ), requireNonNullArgument( max, "max" ) );
    }   //  TimeSlider()

    /**
     *  <p>{@summary Creates a new instance of {@class} for the given day and
     *  the given time zone.}</p>
     *  <p>Once created, the time zone  for the {@class} cannot be
     *  modified.</p>
     *
     *  @param  day The day for the time slider.
     *  @param  timeZone    The time zone.
     *  @param  min The minimum displayed time for the slider.
     *  @param  max The maximum displayed time for the slider.
     *
     */
    public TimeSlider( final LocalDate day, final ZoneId timeZone, final LocalTime min, final LocalTime max )
    {
        super();

        //---* Apply the arguments *-------------------------------------------
        setDay( day );
        m_TimeZoneProperty.set( requireNonNullArgument( timeZone, "timeZone" ) );
        setMax( requireNonNullArgument( max, "max" ) );
        setMin( requireNonNullArgument( min, "min" ) );

        m_MaxValueProperty.set( day.atTime( max ).atZone( timeZone ) );
        m_MinValueProperty.set( day.atTime( min ).atZone( timeZone ) );

        //---* Set the defaults *----------------------------------------------
        setHighValue( m_MaxValueProperty.get().toOffsetDateTime().toOffsetTime() );
        setLowValue( m_MinValueProperty.get().toOffsetDateTime().toOffsetTime() );

        //---* Create and apply the bindings *---------------------------------
        m_MinValueBinding = createObjectBinding( () -> getDay().atTime( getMin() ).atZone( getTimeZone() ), m_MinDisplayProperty );
        m_MinValueProperty.bind( m_MinValueBinding );

        m_MaxValueBinding = createObjectBinding( () -> getDay().atTime( getMax() ).atZone( getTimeZone() ), m_MaxDisplayProperty );
        m_MaxValueProperty.bind( m_MaxValueBinding );

        m_DayProperty.addListener( this::dayChangeListener );

        final var durationBinding = createObjectBinding( () -> Duration.between( getLowValue().atDate( getDay() ), getHighValue().atDate( getDay() ) ), m_LowValueProperty, m_HighValueProperty );
        m_DurationProperty.bind( durationBinding );

        //---* Apply the skin *------------------------------------------------
        setSkin( createDefaultSkin() );
    }   //  TimeSlider()

        /*---------*\
    ====** Methods **==========================================================
        \*---------*/
    /**
     *  {@inheritDoc}
     */
    @Override
    protected final Skin<?> createDefaultSkin()
    {
        final var retValue = new TimeSliderSkin( this );

        //---* Done *----------------------------------------------------------
        return retValue;
    }   //  createDefaultSkin()

    /**
     *  <p>{@summary The implementation of
     *  {@link ChangeListener}
     *  that responds on changes to the
     *  {@linkplain #dayProperty() day property}.}</p>
     *
     *  @param  observable    The observable.
     *  @param  oldValue    The old value.
     *  @param  newValue    The new value.
     */
    @SuppressWarnings( "TypeParameterExtendsFinalClass" )
    private final void dayChangeListener( final ObservableValue<? extends LocalDate> observable, final LocalDate oldValue, final LocalDate newValue )
    {
        if( !Objects.equals( oldValue, newValue ) )
        {
            final var lowValue = m_LowValueProperty.get();
            final var highValue = m_HighValueProperty.get();

            if( oldValue.isBefore( newValue ) )
            {
                m_MaxValueBinding.invalidate();
                m_MaxValueProperty.get();
                m_MinValueBinding.invalidate();
                m_MinValueProperty.get();
            }
            else
            {
                m_MinValueBinding.invalidate();
                m_MinValueProperty.get();
                m_MaxValueBinding.invalidate();
                m_MaxValueProperty.get();
            }

            setHighValue( highValue );
            setLowValue( lowValue );
        }
    }   //  dayChangeListener()

    /**
     *  <p>{@summary Returns a reference to the property that holds the day for
     *  the times.}</p>
     *
     *  @return The property reference.
     */
    public final ObjectProperty<LocalDate> dayProperty() { return m_DayProperty; }

    /**
     *  <p>{@summary Returns a reference to the property that holds the
     *  duration of the time period between
     *  {@linkplain #getLowValue() low}
     *  and
     *  {@linkplain #getHighValue() high}.}</p>
     *
     *  @return The property reference.
     */
    public final ReadOnlyObjectProperty<Duration> durationProperty(){ return m_DurationProperty; }

    /**
     *  <p>{@summary Returns the day for the times.}</p>
     *
     *  @return The day.
     */
    public final LocalDate getDay() { return m_DayProperty.get(); }

    /**
     *  <p>{@summary Returns the duration for the time slider.}</p>
     *
     *  @return The duration.
     */
    public final Duration getDuration() { return m_DurationProperty.get(); }

    /**
     *  <p>{@summary Returns the granularity for the time slider.}</p>
     *
     *  @return The granularity.
     */
    public final Granularity getGranularity() { return m_GranularityProperty.get(); }

    /**
     *  <p>{@summary Returns the current high value for the time slider.}</p>
     *
     *  @return The high value.
     */
    public final OffsetTime getHighValue() { return m_HighValueProperty.get(); }

    /**
     *  <p>{@summary Returns the current low value for the range slider.}</p>
     *
     *  @return The low value.
     */
    public final OffsetTime getLowValue() { return m_LowValueProperty.get(); }

    /**
     *  <p>{@summary Returns the maximum displayed value for this
     *  {@code TimeSlider}.}</p>
     *  <p>23:59:59 is returned if the maximum value has never been set
     *  explicitly.</p>
     *
     *  @return The maximum value for this time slider.
     */
    public final LocalTime getMax() { return m_MaxDisplayProperty.get(); }

    /**
     *  <p>{@summary Returns the minimum displayed value for this
     *  {@code TimeSlider}.}</p>
     *  <p>00:00:00 is returned if the minimum has never been set
     *  explicitly.</p>
     *
     *  @return The minimum value for this time slider.
     */
    public final LocalTime getMin() { return m_MinDisplayProperty.get(); }

    /**
     *  <p>{@summary Returns the time zone that is used to calculate the offset
     *  for the times.}</p>
     *
     *  @return The time zone.
     */
    public final ZoneId getTimeZone() { return m_TimeZoneProperty.get(); }

    /**
     *  <p>{@summary Returns a reference to the property that holds the
     *  granularity for the {@code TimeSlider}.} The granularity determines the
     *  steps size for the time selection.
     *
     *  @return The property reference.
     */
    public final StyleableObjectProperty<Granularity> granularityProperty() { return m_GranularityProperty; }

    /**
     *  <p>{@summary Returns a reference to the property that holds the high
     *  value.}</p>
     *  <p>The high value property represents the current position of the high
     *  value thumb, and is within the allowable range as specified by the
     *  {@link #minDisplayProperty() min}
     *  and
     *  {@link #maxDisplayProperty() max}
     *  properties.</p>
     *
     *  @return The property reference.
     */
    public final ObjectProperty<OffsetTime> highValueProperty() { return m_HighValueProperty; }

    /**
     *  <p>{@summary Returns the flag that controls whether the thumbs will
     *  snap to the tick marks.}</p>
     *
     *  @return {@true} if the thumbs will snap to the tick marks,
     *      otherwise {@false}.
     *
     *  @see #snapToTicksProperty()
     */
    public final boolean isSnapToTicks() { return m_SnapToTicksProperty.get(); }

    /**
     *  <p>{@summary Returns a reference to the property that holds the low
     *  value.}</p>
     *  <p>The low value property represents the current position of the low
     *  value thumb, and is within the allowable range as specified by the
     *  {@link #minDisplayProperty() min}
     *  and
     *  {@link #maxDisplayProperty() max}
     *  properties.</p>
     *
     *  @return The property reference.
     */
    public final ObjectProperty<OffsetTime> lowValueProperty() { return m_LowValueProperty; }

    /**
     *  <p>{@summary Returns a reference to the property that holds the maximum
     *  displayed value for this {@class}.}</p>
     *
     *  @return The property reference.
     */
    public final ObjectProperty<LocalTime> maxDisplayProperty() { return m_MaxDisplayProperty; }

    /**
     *  <p>{@summary Returns a reference to the property that holds the maximum
     *  value for this {@class}.}</p>
     *
     *  @return The property reference.
     */
    public final ReadOnlyObjectProperty<ZonedDateTime> maxValueProperty() { return m_MaxValueProperty; }

    /**
     *  <p>{@summary Returns a reference to the property that holds the minimum
     *  value for this {@class}.}</p>
     *
     *  @return The property reference.
     */
    public final Property<LocalTime> minDisplayProperty() { return m_MinDisplayProperty; }

    /**
     *  <p>{@summary Returns a reference to the property that holds the minimum
     *  for this {@class}.}</p>
     *
     *  @return The property reference.
     */
    public final ReadOnlyObjectProperty<ZonedDateTime> minValueProperty() { return m_MinValueProperty; }

    /**
     *  <p>{@summary Sets the day for this {@class}.}</p>
     *
     *  @param  day The day.
     */
    public final void setDay( final LocalDate day ) { m_DayProperty.set( requireNonNullArgument( day, "day" ) ); }

    /**
     *  <p>{@summary Sets the granularity for this {@class}.}</p>
     *
     *  @param  granularity The granularity.
     */
    public final void setGranularity( final Granularity granularity )
    {
        m_GranularityProperty.set( mapFromNull( granularity, Granularity.QUARTER_HOUR ) );
    }   //  setGranularity()

    /**
     *  <p>{@summary Sets the high value for this {@class}, which may or may
     *  not be clamped to be within the allowable range as specified by the
     *  {@link #minDisplayProperty() min}
     *  and
     *  {@link #maxDisplayProperty() max}
     *  properties.}</p>
     *
     *  @param  highValue   The value.
     */
    public final void setHighValue( final OffsetTime highValue ) { m_HighValueProperty.set( highValue ); }

    /**
     *  <p>{@summary Sets the high value for this {@class}, which may or may
     *  not be clamped to be within the allowable range as specified by the
     *  {@link #minDisplayProperty() min}
     *  and
     *  {@link #maxDisplayProperty() max}
     *  properties.}</p>
     *
     *  @param  highValue   The value.
     */
    public final void setHighValue( final LocalTime highValue )
    {
        final var offsetTime = getDay()
            .atTime( requireNonNullArgument( highValue, "highValue" ) )
            .atZone( getTimeZone() )
            .toOffsetDateTime()
            .toOffsetTime();
        setHighValue( offsetTime );
    }   //  setHighValue()

    /**
     *  <p>{@summary Sets the low value for this {@class}, which may or may not
     *  be clamped to be within the allowable range as specified by the
     *  {@link #minDisplayProperty() min}
     *  and
     *  {@link #maxDisplayProperty() max}
     *  properties.}</p>
     *
     *  @param  lowValue The value.
     */
    public final void setLowValue( final OffsetTime lowValue ) { m_LowValueProperty.set( lowValue ); }

    /**
     *  <p>{@summary Sets the low value for this {@class}, which may or may not
     *  be clamped to be within the allowable range as specified by the
     *  {@link #minDisplayProperty() min}
     *  and
     *  {@link #maxDisplayProperty() max}
     *  properties.}</p>
     *
     *  @param  lowValue The value.
     */
    public final void setLowValue( final LocalTime lowValue )
    {
        final var offsetTime = getDay()
            .atTime( requireNonNullArgument( lowValue, "lowValue" ) )
            .atZone( getTimeZone() )
            .toOffsetDateTime()
            .toOffsetTime();
        setLowValue( offsetTime );
    }   //  setLowValue()

    /**
     *  <p>{@summary Sets the maximum displayed value for this {@class}.}</p>
     *
     *  @param  max The new value.
     */
    public final void setMax( final LocalTime max ) { m_MaxDisplayProperty.set( max ); }

    /**
     *  <p>{@summary Sets the minimum displayed value for this  {@class}.}</p>
     *
     *  @param  min The new value
     */
    public final void setMin( final LocalTime min ) { m_MinDisplayProperty.set( min ); }

    /**
     *  <p>{@summary Sets the flag that controls whether the thumbs will snap
     *  to the tick marks.}</p>
     *
     *  @param  flag    {@true} if the thumbs snaps to the tick marks,
     *      {@false} if not.
     *
     *  @see #snapToTicksProperty()
     */
    public final void setSnapToTicks( final boolean flag ) { m_SnapToTicksProperty.set( flag ); }

    /**
     *  <p>{@summary Returns a reference to the property that holds the flag
     *  that indicates whether the
     *  {@linkplain #lowValueProperty() low value}/{@linkplain #highValueProperty() high value}
     *  thumbs of the {@class} should always be aligned with the tick marks.}
     *  This is honoured even if the tick marks are not shown.</p>
     *
     *  @return The property reference.
     */
    public final BooleanProperty snapToTicksProperty() { return m_SnapToTicksProperty; }

    /**
     *  <p>{@summary Returns a reference to the property that holds the time
     *  zone that is used to determine the offset for the times.}</p>
     *
     *  @return The property reference.
     */
    public final ReadOnlyObjectProperty<ZoneId> timeZoneProperty() { return m_TimeZoneProperty; }
}
//  class TimeSlider

/*
 *  End of File
 */