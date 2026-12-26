package org.openmrs.module.initializer.api.display;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.openmrs.api.APIException;
import org.mockito.MockitoAnnotations;
import org.openmrs.OpenmrsObject;
import org.openmrs.module.initializer.InitializerMessageSource;
import org.openmrs.module.initializer.api.CsvLine;
import org.openmrs.module.initializer.api.CsvParser;

public class DisplaysCsvParserTest {
	
	@Mock
	private InitializerMessageSource msgSource;
	
	@Mock
	private CsvParser someParser;
	
	private DisplayLineProcessor displayProcessor;
	
	private DisplaysCsvParser displayParser;
	
	@Before
	public void setup() {
		MockitoAnnotations.initMocks(this);
		displayParser = new DisplaysCsvParser(new DisplayLineProcessor(msgSource));
		displayParser.setBootstrapParser(someParser);
	}
	
	@Test
	public void getLines_shouldSkipBlankRecordsWithoutLosingLaterValues() throws IOException {
		String csv = "uuid,display\nfirst,One\n\n , \n, Two \n,,\n\n";
		displayParser.setInputStream(new ByteArrayInputStream(csv.getBytes(StandardCharsets.UTF_8)));

		List<String[]> lines = displayParser.getLines();
		assertEquals(2, lines.size());
		assertArrayEquals(new String[] { "first", "One" }, lines.get(0));
		assertArrayEquals(new String[] { null, "Two" }, lines.get(1));
	}

	@Test
	public void bootstrap_shouldBootstrapObjectGivenUuidPresentAndObjectNotVoid() {
		// Setup
		CsvLine line = new CsvLine(new String[] { "uuid", "void/retire" },
		        new String[] { "d9e04a9d-d534-4a02-9c40-1c173f3d1d4b", "False" });
		
		// Replay
		OpenmrsObject obj = displayParser.bootstrap(line);
		
		// Verify
		verify(someParser, times(1)).bootstrap(line);
	}
}
