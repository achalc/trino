/*
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package io.trino.plugin.iceberg;

import org.junit.jupiter.api.Test;

import java.nio.file.FileAlreadyExistsException;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class TestIcebergMergeSinkRetry
{
    @Test
    public void testFindFileAlreadyExistsExceptionDirect()
    {
        FileAlreadyExistsException directException = new FileAlreadyExistsException("file exists");
        Optional<FileAlreadyExistsException> result = IcebergMergeSink.findFileAlreadyExistsException(directException);

        assertThat(result).isPresent();
        assertThat(result.get()).isSameAs(directException);
    }

    @Test
    public void testFindFileAlreadyExistsExceptionWrappedOnce()
    {
        FileAlreadyExistsException innerException = new FileAlreadyExistsException("file exists");
        RuntimeException wrappedException = new RuntimeException("wrapper", innerException);

        Optional<FileAlreadyExistsException> result = IcebergMergeSink.findFileAlreadyExistsException(wrappedException);

        assertThat(result).isPresent();
        assertThat(result.get()).isSameAs(innerException);
    }

    @Test
    public void testFindFileAlreadyExistsExceptionDeeplyNested()
    {
        FileAlreadyExistsException innerException = new FileAlreadyExistsException("deeply nested");
        RuntimeException level1 = new RuntimeException("level1", innerException);
        RuntimeException level2 = new RuntimeException("level2", level1);
        RuntimeException level3 = new RuntimeException("level3", level2);

        Optional<FileAlreadyExistsException> result = IcebergMergeSink.findFileAlreadyExistsException(level3);

        assertThat(result).isPresent();
        assertThat(result.get()).isSameAs(innerException);
    }

    @Test
    public void testFindFileAlreadyExistsExceptionNotPresent()
    {
        RuntimeException otherException = new RuntimeException("some other error");

        Optional<FileAlreadyExistsException> result = IcebergMergeSink.findFileAlreadyExistsException(otherException);

        assertThat(result).isEmpty();
    }

    @Test
    public void testFindFileAlreadyExistsExceptionNestedOtherException()
    {
        IllegalStateException innerException = new IllegalStateException("not file exists");
        RuntimeException wrappedException = new RuntimeException("wrapper", innerException);

        Optional<FileAlreadyExistsException> result = IcebergMergeSink.findFileAlreadyExistsException(wrappedException);

        assertThat(result).isEmpty();
    }

    @Test
    public void testFindFileAlreadyExistsExceptionNull()
    {
        Optional<FileAlreadyExistsException> result = IcebergMergeSink.findFileAlreadyExistsException(null);

        assertThat(result).isEmpty();
    }
}
