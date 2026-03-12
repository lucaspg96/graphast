/*
 * MIT License
 *
 * Copyright (c) 2017 Insight Data Science Lab
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
*/

package br.ufc.insightlab.graphast.serialization;

import java.io.File;

/**
 * Utility methods for graph serialization file management.
 */
public class SerializationUtils {

	private SerializationUtils() {}

	/**
	 * Ensures the path ends with a '/'.
	 * @param path the directory path.
	 * @return the path with a trailing '/'.
	 */
	public static String ensureDirectory(String path) {
		if (!path.endsWith("/"))
			return path + "/";
		return path;
	}

    public static boolean deleteMMapGraph(String path) {
        String directory = ensureDirectory(path);

        File f = new File(directory);
        boolean ok = true;

        if (f.exists()) {
            ok = new File(directory + "nodes.mmap").delete();
            ok = new File(directory + "edges.mmap").delete() && ok;
            ok = new File(directory + "treeMap.mmap").delete() && ok;
            ok = f.delete() && ok;
        }

        return ok;
    }

	/**
	 * Deletes the {@code <path>.graphast} file produced by {@link JavaGraphSerializer}.
	 *
	 * @param path the path passed to {@link JavaGraphSerializer#save} (without extension).
	 * @return {@code true} if the file was deleted or did not exist; {@code false} on error.
	 */
	public static boolean deleteSerializedGraph(String path) {
		File f = new File(path + ".graphast");
		if (!f.exists()) return true;
		return f.delete();
	}

}
