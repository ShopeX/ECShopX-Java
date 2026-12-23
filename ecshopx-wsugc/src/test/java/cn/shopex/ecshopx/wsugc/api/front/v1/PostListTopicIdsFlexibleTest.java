/**
 * Copyright 2019-2026 ShopeX
 *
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

package cn.shopex.ecshopx.wsugc.api.front.v1;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import cn.shopex.ecshopx.common.exception.BadRequestException;
import java.lang.reflect.Method;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

/**
 * ECX-11786：笔记列表 topics 兼容 qs indices（topics[0]=3）、PHP 风格（topics[]=3）
 * 与标准 repeat（topics=3&topics=7）三种数组传参格式。
 */
class PostListTopicIdsFlexibleTest {

	@Test
	void indicesFormatTopicsN() throws Exception {
		MockHttpServletRequest request = new MockHttpServletRequest();
		request.addParameter("topics[0]", "3");
		request.addParameter("topics[1]", "7");
		assertThat(invoke(request)).containsExactly(3L, 7L);
	}

	@Test
	void phpBracketFormatTopics() throws Exception {
		MockHttpServletRequest request = new MockHttpServletRequest();
		request.addParameter("topics[]", "3");
		request.addParameter("topics[]", "7");
		assertThat(invoke(request)).containsExactly(3L, 7L);
	}

	@Test
	void repeatFormatTopics() throws Exception {
		MockHttpServletRequest request = new MockHttpServletRequest();
		request.addParameter("topics", "3");
		request.addParameter("topics", "7");
		assertThat(invoke(request)).containsExactly(3L, 7L);
	}

	@Test
	void mixedFormatsDedup() throws Exception {
		MockHttpServletRequest request = new MockHttpServletRequest();
		request.addParameter("topics", "3");
		request.addParameter("topics[0]", "3");
		request.addParameter("topics[]", "7");
		assertThat(invoke(request)).containsExactly(3L, 7L);
	}

	@Test
	void absentTopicsGivesEmptyList() throws Exception {
		MockHttpServletRequest request = new MockHttpServletRequest();
		request.addParameter("page", "1");
		assertThat(invoke(request)).isEmpty();
	}

	@Test
	void nonNumericTopicValueFailsWith400Style() {
		MockHttpServletRequest request = new MockHttpServletRequest();
		request.addParameter("topics[0]", "abc");
		assertThatThrownBy(() -> {
				try {
					invoke(request);
				} catch (Exception e) {
					if (e.getCause() instanceof RuntimeException re) {
						throw re;
					}
					throw e;
				}
			})
				.isInstanceOf(BadRequestException.class)
				.hasMessage("参数类型错误: topics");
	}

	@SuppressWarnings("unchecked")
	private static List<Long> invoke(MockHttpServletRequest request) throws Exception {
		Method m = PostController.class.getDeclaredMethod("collectTopicIdsFlexible", jakarta.servlet.http.HttpServletRequest.class);
		m.setAccessible(true);
		return (List<Long>) m.invoke(null, request);
	}
}
