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

package cn.shopex.ecshopx.distribution.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.ArrayList;

/**
 * 仅 OpenAPI 文档；获取店铺标签详情成功信封（**标准 ApiResult**，DistributorTagsController:782-792）。
 * data 两形态（{@code DistributorTagsGetInfoService.getOneRowWithLang} 按 company_id + tag_id selectOne）：
 * 1) 路径 tagId 无效（tryParseTagId empty）或标签不存在 → {@code ApiResult.ok(Collections.emptyList())} → **[]（空数组）**；
 * 2) 命中 → 标签行恒 10 键（复用 {@code DistributionTagListRow}，applyTagFields 按语言覆盖）。
 */
@Schema(name = "DistributionTagGetSuccessEnvelope")
public class DistributionTagGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "标签行（10 键对象）或 []（路径 id 无效/标签不存在）",
			oneOf = {DistributionTagListSuccessEnvelopeDoc.DistributionTagListRowDoc.class, DistributionTagGetEmptyArrayDoc.class})
	public Object data;

	@Schema(
			name = "DistributionTagGetEmptyArray",
			description = "空数组形态：**恒 []**（路径 tagId 无效或标签不存在）")
	public static class DistributionTagGetEmptyArrayDoc extends ArrayList<Object> {

		private static final long serialVersionUID = 1L;
	}
}