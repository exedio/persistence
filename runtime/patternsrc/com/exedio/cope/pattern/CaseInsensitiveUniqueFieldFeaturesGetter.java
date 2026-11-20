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

import com.exedio.cope.instrument.FeaturesGetter;
import java.util.List;

final class CaseInsensitiveUniqueFieldFeaturesGetter implements FeaturesGetter<CaseInsensitiveUniqueField>
{
	@Override
	public List<?> get(final CaseInsensitiveUniqueField feature)
	{
		final var fields = feature.getUniqueConstraint().getFields();
		return fields.subList(1, fields.size());
	}
}
