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

package cn.shopex.ecshopx.promotions.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；拼团列表**业务失败**信封（**HTTP 仍 200**，类级 {@code resource = DINGO}
 * → {@code {"data":{message,status_code:422}}}）。
 *
 * <p>唯一可证文案：**获取拼团活动列表失败**（i18n {@code promotions.groups.activity_list_failed}，
 * zh_CN；默认 messages.properties 为英文 "Failed to get the group promotion activity list"），
 * 三种触发全部来自 {@code view} 校验：
 * <ul>
 *   <li>view 传了但 trim 后为空白</li>
 *   <li>view 前导数字段解析后仍非整数（如超长数字串）</li>
 *   <li>view 解析结果不是 1 或 2（**含非数字串——前导数字解析返回 "0" → 0 不在 {1,2}**）</li>
 * </ul>
 *
 * <p>**page / pageSize / keywords / group_goods_type 都不校验**：
 * page/pageSize 非整数静默回落 1/20；keywords 与 group_goods_type 无匹配只是 list=[]。
 */
@Schema(
		name = "PromotionsFrontGroupsListBizFailEnvelope",
		description = "拼团列表业务失败信封（HTTP 200，data.status_code=422）")
public class PromotionsFrontGroupsListBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PromotionsFrontGroupsListBizFailDataDoc data;

	@Schema(name = "PromotionsFrontGroupsListBizFailData")
	public static class PromotionsFrontGroupsListBizFailDataDoc {

		@Schema(description = "错误文案，固定「获取拼团活动列表失败」（view 非法）", example = "获取拼团活动列表失败")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}