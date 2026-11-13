/*
 * Copyright (C) 2004-2015  exedio GmbH (www.exedio.com)
 *
 * This library is free software; you can redistribute it and/or
 * modify it under the terms of the GNU Lesser General Public
 * License as published by the Free Software Foundation; either
 * version 2.1 of the License, or (at your option) any later version.
 *
 * This library is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 * Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with this library; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place, Suite 330, Boston, MA  02111-1307  USA
 */

package com.exedio.cope.pattern;

import static java.lang.annotation.ElementType.FIELD;

import com.exedio.cope.instrument.WrapAnnotateInterim;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Specifies an enum facet to be the fallback key of an {@link EnumMapField}.
 * To be enabled via {@link EnumMapField#fallbackToAnnotated()}.
 * There must be exactly one facet annotated by @CopeEnumFallback.
 */
@Target(FIELD)
@Retention(RetentionPolicy.RUNTIME)
@WrapAnnotateInterim
public @interface CopeEnumFallback
{
	// empty
}
