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
 * 仅 OpenAPI 文档；评论详情成功 data（恒 1 键 comment_info；comment_id 缺失/空白/非整数/查无本租户行 → null 不报错）。
 */
@Schema(name = "WsugcCommentDetailData")
public class WsugcCommentDetailDataDoc {

	@Schema(description = "评论详情（命中 → 键排序行；未命中 → null）", nullable = true)
	public WsugcCommentDetailInfoDoc comment_info;
}
