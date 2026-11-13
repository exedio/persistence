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

package com.exedio.filevault;

import static com.exedio.cope.tojunit.Assert.assertFails;
import static com.exedio.cope.tojunit.TestSources.single;
import static com.exedio.cope.vault.VaultTester.serviceParameters;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.exedio.cope.util.Sources;
import com.exedio.cope.vault.VaultProperties;
import com.exedio.cope.vault.VaultService;
import com.exedio.filevault.VaultFileService.Props;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

/**
 * @see VaultFileServiceNotWriteablePropsTest
 */
public class VaultFileServiceNotWriteableTest extends AbstractVaultFileServiceTest
{
	@Override
	protected VaultService maskService(final VaultService originalService)
	{
		final Props props = new Props(Sources.cascade(
				single("root", getRoot())));
		assertEquals(true, props.writable);
		return new VaultFileService(
				serviceParameters(VaultProperties.factory().create(Sources.cascade(
						single("algorithm", ALGORITHM),
						single("default.service", getServiceClass()),
						single("default.service.root", "DUMMY"))),
						"testBucket",
						false), // not writable
				props);
	}

	@Override
	protected VaultService maskServicePut(final VaultService service)
	{
		putService = (VaultFileService)service;
		return service;
	}

	@BeforeEach
	final void setUp() throws IOException
	{
		// is not created by AbstractVaultFileServiceTest because service is not writable, thus has no stagingDir
		Files.createDirectory(putService.stagingDir);
	}

	private VaultFileService putService;

	@Test void serviceProperties()
	{
		final VaultFileService service = (VaultFileService)getService();
		assertEquaFA(null, service.fileAttributes());
		assertEquals(null, service.filePermissionsAfterwards);
		assertEquals(null, service.fileGroup);
		assertEquals("l=3", service.directory.toString());
		assertEquaFA(null, service.directoryAttributes());
		assertEquals(null, service.directoryPermissionsAfterwards);
		assertEquals(null, service.directoryGroup);
		assertEquals(null, service.stagingDir);
	}

	@Test void putFails()
	{
		final VaultFileService service = (VaultFileService)getService();
		final String hash = hash("abcdef01234567");
		assertStagingNull(
				() -> service.put(hash, new byte[]{1,2,3}));
		assertStagingNull(
				() -> service.put(hash, new ByteArrayInputStream(new byte[]{1,2,3})));
		assertStagingNull(
				() -> service.put(hash, Paths.get("putFails")));
	}

	private static void assertStagingNull(final Executable executable)
	{
		final NullPointerException e = assertFails(
				executable,
				NullPointerException.class,
				null);
		final StackTraceElement steFiles = e.getStackTrace()[1];
		assertAll(
				() -> assertEquals("java.nio.file.Files", steFiles.getClassName()),
				() -> assertEquals("createTempFile", steFiles.getMethodName()));
		final StackTraceElement steService = e.getStackTrace()[2];
		assertAll(
				() -> assertEquals("com.exedio.filevault.VaultFileService", steService.getClassName()),
				() -> assertEquals("createStagingFile", steService.getMethodName()));
	}
}
