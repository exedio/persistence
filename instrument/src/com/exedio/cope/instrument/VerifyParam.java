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

package com.exedio.cope.instrument;

final class VerifyParam
{
	@SuppressWarnings("CallToSystemGetenv") // OK: that's the point of relying on an environment variable
	private boolean value = ENV_VALUE.equals(System.getenv(ENV_KEY));
	private boolean valueByEnv = true;

	/**
	 * Environment variable CI is some kind of standard:
	 * <a href="https://docs.github.com/en/actions/reference/workflows-and-actions/variables#default-environment-variables">github</a>
	 * <a href="https://docs.gitlab.com/ci/variables/predefined_variables/#predefined-variables">gitlab</a>
	 * <a href="https://circleci.com/docs/reference/variables/#built-in-environment-variables">circleci</a>
	 * <a href="https://docs.travis-ci.com/user/environment-variables/#default-environment-variables">travis-ci</a>
	 * <a href="https://github.com/jenkinsci/jenkins/issues/17334">jenkins</a>
	 */
	private static final String ENV_KEY = "CI";
	private static final String ENV_VALUE = "true";

	void set(final boolean value)
	{
		this.value = value;
		valueByEnv = false;
	}

	boolean isSet()
	{
		return value;
	}

	boolean isSetAndLog()
	{
		if(value)
			System.out.println("Instrumenting in verify mode (" + (valueByEnv ? "because "+ENV_KEY+'='+ENV_VALUE : "set explicitly") + ").");

		return value;
	}
}
