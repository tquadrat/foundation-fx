/*
 * ============================================================================
 * Copyright © 2002-2026 by Thomas Thrien.
 * All Rights Reserved.
 * ============================================================================
 * Licensed to the public under the agreements of the GNU Lesser General Public
 * License, version 3.0 (the "License"). You may obtain a copy of the License at
 *
 *      http://www.gnu.org/licenses/lgpl.html
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
 * License for the specific language governing permissions and limitations
 * under the License.
 */

package org.tquadrat.foundation.fx.internal;

import static org.apiguardian.api.API.Status.INTERNAL;
import static org.tquadrat.foundation.lang.Objects.requireNonNullArgument;
import static org.tquadrat.foundation.lang.Objects.requireNotEmptyArgument;

import java.net.URL;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

import org.apiguardian.api.API;
import org.tquadrat.foundation.annotation.ClassVersion;
import org.tquadrat.foundation.fx.beans.SceneUserData;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 *  <p>{@summary The abstract base class for user data beans that can be used
 *  with several JavaFX entities.}</p>
 *
 *  @param  <A> The class of the JavaFX application.
 *
 *  @version $Id: FXUserDataBean.java 1362 2026-12-27 10:22:01Z tquadrat $
 *  @author Thomas Thrien - thomas.thrien@tquadrat.org
 *  @UMLGraph.link
 *  @since 0.1.0
 */
@SuppressWarnings( "AbstractClassWithoutAbstractMethods" )
@ClassVersion( sourceVersion = "$Id: FXUserDataBean.java 1362 2026-12-27 10:22:01Z tquadrat $" )
@API( status = INTERNAL, since = "0.1.0" )
public abstract sealed class FXUserDataBean<A extends Application>
    permits SceneUserData
{
        /*------------*\
    ====** Attributes **=======================================================
        \*------------*/
    /**
     *  <p>{@summary A reference to the application's main class.}</p>
     */
    private final A m_Application;

    /**
     *  <p>{@summary The URL for the application's main CSS file.}</p>
     */
    @SuppressWarnings( "OptionalUsedAsFieldOrParameterType" )
    private Optional<URL> m_ApplicationCSS = Optional.empty();

    /**
     *  <p>{@summary A reference to the application's primary stage.}</p>
     */
    private final Stage m_PrimaryStage;

    /**
     *  <p>{@summary The additional properties.}</p>
     */
    private final Map<String,Object> m_Properties = new TreeMap<>();

        /*--------------*\
    ====** Constructors **=====================================================
        \*--------------*/
    /**
     *  <p>{@summary {@constructor}}</p>
     *
     *  @param  application The reference for the application's main class.
     *  @param  primaryStage    The reference for the application's primary
     *      stage.
     */
    protected FXUserDataBean( final A application, final Stage primaryStage )
    {
        m_Application = requireNonNullArgument( application, "application" );
        m_PrimaryStage = requireNonNullArgument( primaryStage, "primaryStage" );
    }   //  FXUserDataBean()

        /*---------*\
    ====** Methods **==========================================================
        \*---------*/
    /**
     *  <p>{@summary Returns the reference to the application's main
     *  class.}</p>
     *
     *  @return The application class.
     */
    public final A getApplication() { return m_Application; }

    /**
     *  <p>{@summary Returns the URL for tha application's main CSS file.}</p>
     *
     *  @return An instance of
     *      {@link Optional}
     *      that holds the CSS URL.
     */
    public final Optional<URL> getApplicationCSS() { return m_ApplicationCSS; }

    /**
     *  <p>{@summary Returns the reference to the application's primary
     *  stage.}</p>
     *
     *  @return The primary stage
     */
    public final Stage getPrimaryStage() { return m_PrimaryStage; }

    /**
     *  <p>{@summary Returns the property with the given name.}</p>
     *
     *  @param  name    The name of the property.
     *  @return An instance of
     *      {@link Optional}
     *      that holds the property.
     */
    public final Optional<Object> getProperty( final String name )
    {
        final var retValue = Optional.ofNullable( m_Properties.get( requireNotEmptyArgument( name, "name" ) ) );

        //---* Done *----------------------------------------------------------
        return retValue;
    }   //  getProperty()

    /**
     *  <p>{@summary Checks whether a property with the given name exists.}</p>
     *
     *  @param  name    The name of the property.
     *  @return {@true} if there is a property with the given name (that
     *      can still be {@null}), {@false} otherwise.
     */
    public final boolean hasProperty( final String name ) { return m_Properties.containsKey( requireNotEmptyArgument( name, "name" ) ); }

    /**
     *  <p>{@summary Removes the property with the given name; nothing happens
     *  if there is no property with the given name.}</p>
     *
     *  @param  name    The name of the property.
     */
    public final void removeProperty( final String name ) { m_Properties.remove( requireNotEmptyArgument( name, "name" ) ); }

    /**
     *  <p>{@summary Sets the URL for the application's CSS file.}</p>
     *
     *  @param  cssURL  The URL for the CSS file.
     */
    public final void setApplicationCSS( final URL cssURL ) { m_ApplicationCSS = Optional.of( requireNonNullArgument( cssURL, "cssURL" ) ); }

    /**
     *  <p>{@summary Sets the property with the given name to the given
     *  value.}</p>
     *
     *  @param  name    The name of the property.
     *  @param  value   The new value of the property; this can be
     *      {@null}.
     */
    public final void setProperty( final String name, final Object value )
    {
        m_Properties.put( requireNotEmptyArgument( name, "name" ), value );
    }   //  setProperty()
}
//  class FXUserDataBean

/*
 *  End of File
 */