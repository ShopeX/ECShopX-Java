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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取分类页页面风格设置成功信封，对应
 * {@code ApiResult.ok(CategoryPageSettingRedisService.getCategoryPageSetting(companyId))}：
 * Redis {@code CategoryPageSetting:{companyId}} 无值/空白 → data={style:"category"}；
 * 正常存储（save 仅写 {style}）→ data={style:"category"|"items"}；
 * **存储 JSON 损坏/非容器 → data=null**；对象/数组透传（防御分支，正常写入不可达）。
 */
@Schema(name = "CompanysCategoryPageSettingGetSuccessEnvelope")
public class CompanysCategoryPageSettingGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "分类页风格设置（正常恒 {style}；存储 JSON 损坏/非容器时为 null）")
	public CompanysCategoryPageSettingGetDataDoc data;

	@Schema(name = "CompanysCategoryPageSettingGetData")
	public static class CompanysCategoryPageSettingGetDataDoc {

		@Schema(
				description = "页面风格：category 分类风格（缺省）/ items 商品风格（save 枚举校验仅这两值；"
						+ "读取为 Redis 透传，异常存储可出现其他键值）",
				example = "category")
		public String style;
	}
}