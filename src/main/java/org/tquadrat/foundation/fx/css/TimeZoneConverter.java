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

package org.tquadrat.foundation.fx.css;

import static org.apiguardian.api.API.Status.INTERNAL;
import static org.apiguardian.api.API.Status.STABLE;
import static org.tquadrat.foundation.util.DateTimeUtils.getZoneIdAliasMap;
import static org.tquadrat.foundation.util.DateTimeUtils.retrieveCachedZoneId;

import java.time.ZoneId;

import org.apiguardian.api.API;
import org.tquadrat.foundation.annotation.ClassVersion;
import org.tquadrat.foundation.annotation.UtilityClass;
import org.tquadrat.foundation.exception.PrivateConstructorForStaticClassCalledError;
import javafx.css.ParsedValue;
import javafx.css.StyleConverter;
import javafx.scene.text.Font;

/**
 *  <p>{@summary An implementation of
 *  {@link javafx.css.StyleConverter}
 *  for time zones (more precise, for
 *  {@link ZoneId}s).}</p>
 *
 *  @author Thomas Thrien - thomas.thrien@tquadrat.org
 *  @version $Id: TimeZoneConverter.java 1362 2026-12-27 10:22:01Z tquadrat $
 *  @since 0.4.6
 *
 *  @UMLGraph.link
 */
@ClassVersion( sourceVersion = "$Id: TimeZoneConverter.java 1362 2026-12-27 10:22:01Z tquadrat $" )
@API( status = STABLE, since = "0.4.6" )
public final class TimeZoneConverter extends StyleConverter<String,ZoneId>
{
        /*---------------*\
    ====** Inner Classes **====================================================
        \*---------------*/
    /**
     *  <p>{@summary The instance holder for this class.}</p>
     *
     *  @author Thomas Thrien - thomas.thrien@tquadrat.org
     *  @version $Id: TimeZoneConverter.java 1362 2026-12-27 10:22:01Z tquadrat $
     *  @since 0.4.6
     */
    @SuppressWarnings( "NewClassNamingConvention" )
    @ClassVersion( sourceVersion = "$Id: TimeZoneConverter.java 1362 2026-12-27 10:22:01Z tquadrat $" )
    @API( status = INTERNAL, since = "0.4.6" )
    @UtilityClass
    private static final class Holder
    {
            /*------------------------*\
        ====** Static Initialisations **=======================================
            \*------------------------*/
        /**
         *  <p>{@summary The one and only instance of
         *  {@link TimeZoneConverter}.}</p>
         */
        static final TimeZoneConverter INSTANCE = new TimeZoneConverter();

            /*--------------*\
        ====** Constructors **=================================================
            \*--------------*/
        /**
         *  <p>{@summary {@noInstance}}</p>
         */
        private Holder() { throw new PrivateConstructorForStaticClassCalledError( Holder.class ); }
    }
    //  class Holder

        /*--------------*\
    ====** Constructors **=====================================================
        \*--------------*/
    /**
     *  <p>{@summary {@constructor}}</p>
     */
    private TimeZoneConverter() { /* Just exists */ }

        /*---------*\
    ====** Methods **==========================================================
        \*---------*/
    /**
     *  {@inheritDoc}
     */
    @Override
    public final ZoneId convert( final ParsedValue<String,ZoneId> value, final Font font )
    {
        final var retValue = retrieveCachedZoneId( value.getValue(), getZoneIdAliasMap() );

        //---* Done *----------------------------------------------------------
        return retValue;
    }   //  convert()

    /**
     *  <p>{@summary Returns a reference to the one and only instance of
     *  {@code TimeZoneConverter}.}</p>
     *
     *  @return The time zone converter.
     */
    public static final StyleConverter<String,ZoneId> getInstance() { return Holder.INSTANCE; }

    /**
     *  {@inheritDoc}
     */
    @Override
    public final String toString() { return "TimeZoneConverter";  }
}
//  class TimeZoneConverter

/*
 *  End of File
 */