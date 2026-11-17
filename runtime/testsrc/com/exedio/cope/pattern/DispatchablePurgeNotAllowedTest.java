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

import static com.exedio.cope.PrometheusMeterRegistrar.getMeters;
import static com.exedio.cope.instrument.Visibility.NONE;
import static com.exedio.cope.tojunit.Assert.assertFails;
import static java.util.Arrays.asList;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.exedio.cope.Condition;
import com.exedio.cope.Item;
import com.exedio.cope.instrument.WrapperType;
import com.exedio.cope.util.JobContexts;
import com.exedio.cope.util.Sources;
import java.util.List;
import org.junit.jupiter.api.Test;

public class DispatchablePurgeNotAllowedTest
{
	@Test void testFailures()
	{
		assertFails(
				() -> AnItem.toTarget.isNoPurge(null),
				IllegalArgumentException.class,
				"noPurge hasn't been allowed for Dispatcher AnItem.toTarget by method allowPurge()");
		assertFails(
				() -> AnItem.toTarget.setNoPurge(null, true),
				IllegalArgumentException.class,
				"noPurge hasn't been allowed for Dispatcher AnItem.toTarget by method allowPurge()");
		final var properties = DispatcherPurgeProperties.factory().create(Sources.EMPTY);
		final var ctx = JobContexts.EMPTY;
		assertFails(
				() -> AnItem.purgeToTarget(properties, ctx),
				IllegalArgumentException.class,
				"purge hasn't been allowed for Dispatcher AnItem.toTarget by method allowPurge()");
		final var restriction = Condition.ofTrue();
		assertFails(
				() -> AnItem.purgeToTarget(properties, restriction, ctx),
				IllegalArgumentException.class,
				"purge hasn't been allowed for Dispatcher AnItem.toTarget by method allowPurge()");
	}

	@Test void testSourceFeatures()
	{
		assertEquals(List.of(
				AnItem.toTarget.getPending(),
				AnItem.toTarget.getUnpend()),
				AnItem.toTarget.getSourceFeatures());
		assertEquals(null, AnItem.toTarget.getNoPurge());
	}

	@Test void testWithoutPurgeAfterAllow()
	{
		final var d = Dispatcher.create((final AnItem i) -> { throw new AssertionError(); }).allowPurge();
		assertFails(
				d::withoutPurgeLEGACY,
				IllegalArgumentException.class,
				"allowsPurge and withoutPurgeLEGACY contradict each other");
	}

	@Test void testAllowAfterWithoutPurge()
	{
		final var d = Dispatcher.create((final AnItem i) -> { throw new AssertionError(); }).withoutPurgeLEGACY();
		assertFails(
				d::allowPurge,
				IllegalArgumentException.class,
				"allowsPurge and withoutPurgeLEGACY contradict each other");
	}

	@Test void testMeters()
	{
		assertEquals(asList(
				"dispatch result=failure",
				"dispatch result=success",
				"probe"), // no "purge"
				getMeters(AnItem.toTarget));
	}

	@WrapperType(constructor=NONE, genericConstructor=NONE, indent=2, comments=false)
	private static final class AnItem extends Item
	{
		static final Dispatcher toTarget = Dispatcher.create((AnItem i) -> { throw new AssertionError(); });

		/**
		 * Is not instrumented, because purge is not enabled by {@link Dispatcher#allowPurge()}.
		 */
		@SuppressWarnings({"UnnecessarilyQualifiedStaticUsage", "unused"})
		boolean isToTargetNoPurge()
		{
			return AnItem.toTarget.isNoPurge(this);
		}

		/**
		 * Is not instrumented, because purge is not enabled by {@link Dispatcher#allowPurge()}.
		 */
		@SuppressWarnings({"UnnecessarilyQualifiedStaticUsage", "unused"})
		void setToTargetNoPurge(final boolean noPurge)
		{
			AnItem.toTarget.setNoPurge(this,noPurge);
		}

		/**
		 * Is not instrumented, because purge is not enabled by {@link Dispatcher#allowPurge()}.
		 */
		@SuppressWarnings("UnnecessarilyQualifiedStaticUsage")
		static void purgeToTarget(@javax.annotation.Nonnull final com.exedio.cope.pattern.DispatcherPurgeProperties properties,@javax.annotation.Nonnull final com.exedio.cope.util.JobContext ctx)
		{
			AnItem.toTarget.purge(properties,ctx);
		}

		/**
		 * Is not instrumented, because purge is not enabled by {@link Dispatcher#allowPurge()}.
		 */
		@SuppressWarnings("UnnecessarilyQualifiedStaticUsage")
		static void purgeToTarget(@javax.annotation.Nonnull final com.exedio.cope.pattern.DispatcherPurgeProperties properties,@javax.annotation.Nonnull final com.exedio.cope.Condition restriction,@javax.annotation.Nonnull final com.exedio.cope.util.JobContext ctx)
		{
			AnItem.toTarget.purge(properties,restriction,ctx);
		}

		@com.exedio.cope.instrument.Generated
		@java.lang.SuppressWarnings({"RedundantSuppression","TypeParameterExtendsFinalClass","UnnecessarilyQualifiedStaticUsage"})
		static void dispatchToTarget(@javax.annotation.Nonnull final com.exedio.cope.pattern.Dispatcher.Config config,@javax.annotation.Nonnull final com.exedio.cope.util.JobContext ctx)
		{
			AnItem.toTarget.dispatch(AnItem.class,config,ctx);
		}

		@com.exedio.cope.instrument.Generated
		@java.lang.SuppressWarnings({"RedundantSuppression","TypeParameterExtendsFinalClass","UnnecessarilyQualifiedStaticUsage"})
		static void dispatchToTarget(@javax.annotation.Nonnull final com.exedio.cope.pattern.Dispatcher.Config config,@javax.annotation.Nonnull final java.lang.Runnable probe,@javax.annotation.Nonnull final com.exedio.cope.util.JobContext ctx)
		{
			AnItem.toTarget.dispatch(AnItem.class,config,probe,ctx);
		}

		@com.exedio.cope.instrument.Generated
		@java.lang.SuppressWarnings({"RedundantSuppression","TypeParameterExtendsFinalClass","UnnecessarilyQualifiedStaticUsage"})
		boolean isToTargetPending()
		{
			return AnItem.toTarget.isPending(this);
		}

		@com.exedio.cope.instrument.Generated
		@java.lang.SuppressWarnings({"RedundantSuppression","TypeParameterExtendsFinalClass","UnnecessarilyQualifiedStaticUsage"})
		void setToTargetPending(final boolean pending)
		{
			AnItem.toTarget.setPending(this,pending);
		}

		@com.exedio.cope.instrument.Generated
		@java.lang.SuppressWarnings({"RedundantSuppression","TypeParameterExtendsFinalClass","UnnecessarilyQualifiedStaticUsage"})
		@javax.annotation.Nullable
		java.util.Date getToTargetLastSuccessDate()
		{
			return AnItem.toTarget.getLastSuccessDate(this);
		}

		@com.exedio.cope.instrument.Generated
		@java.lang.SuppressWarnings({"RedundantSuppression","TypeParameterExtendsFinalClass","UnnecessarilyQualifiedStaticUsage"})
		@javax.annotation.Nullable
		java.lang.Long getToTargetLastSuccessElapsed()
		{
			return AnItem.toTarget.getLastSuccessElapsed(this);
		}

		@com.exedio.cope.instrument.Generated
		@java.lang.SuppressWarnings({"RedundantSuppression","TypeParameterExtendsFinalClass","UnnecessarilyQualifiedStaticUsage"})
		@javax.annotation.Nonnull
		java.util.List<com.exedio.cope.pattern.Dispatcher.Run> getToTargetRuns()
		{
			return AnItem.toTarget.getRuns(this);
		}

		@com.exedio.cope.instrument.Generated
		@java.lang.SuppressWarnings({"RedundantSuppression","TypeParameterExtendsFinalClass","UnnecessarilyQualifiedStaticUsage"})
		@javax.annotation.Nonnull
		java.util.List<com.exedio.cope.pattern.Dispatcher.Run> getToTargetFailures()
		{
			return AnItem.toTarget.getFailures(this);
		}

		@com.exedio.cope.instrument.Generated
		@java.lang.SuppressWarnings({"RedundantSuppression","TypeParameterExtendsFinalClass","UnnecessarilyQualifiedStaticUsage"})
		@javax.annotation.Nonnull
		static com.exedio.cope.ItemField<AnItem> toTargetRunParent()
		{
			return AnItem.toTarget.getRunParent(AnItem.class);
		}

		@com.exedio.cope.instrument.Generated
		@java.io.Serial
		private static final long serialVersionUID = 1l;

		@com.exedio.cope.instrument.Generated
		private static final com.exedio.cope.Type<AnItem> TYPE = com.exedio.cope.TypesBound.newType(AnItem.class,AnItem::new);

		@com.exedio.cope.instrument.Generated
		private AnItem(final com.exedio.cope.ActivationParameters ap){super(ap);}
	}
}
