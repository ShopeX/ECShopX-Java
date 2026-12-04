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


package cn.shopex.ecshopx.wsugc.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；评论列表 pager（恒 3 键，键排序）。
 */
@Schema(name = "WsugcCommentListPager")
public class WsugcCommentListPagerDoc {

	@Schema(description = "总数", example = "1")
	public Long count;

	@Schema(description = "页码回显", example = "1")
	public Integer page_no;

	@Schema(description = "每页条数回显", example = "30")
	public Integer page_size;
}
