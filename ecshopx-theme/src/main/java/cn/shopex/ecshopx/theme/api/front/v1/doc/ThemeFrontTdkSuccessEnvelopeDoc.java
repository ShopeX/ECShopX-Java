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

package cn.shopex.ecshopx.theme.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；C 端 TDK 配置成功信封（**标准 ApiResult**，theme front
 * PagesTemplateController.getTdk → TdkGivenSaveService.getGlobalSetInfo(String, String)）。
 *
 * <p>数据源 **Redis TdkGlobal_{suffix}**，按请求语言取切片。**suffix 三态**：
 * query company_id 非空白 → 原样字符串（**不做数字校验**）；否则有 H5 claims → 解析出的 company_id；
 * 都没有 → **空串**（即读 TdkGlobal_ 键）。
 *
 * <p>**data 三形态**：
 * <ul>
 *   <li>命中语言切片 → **4 键对象**（保存端写 title/mate_description/mate_keywords/update_time）</li>
 *   <li>Redis 键缺失/空/"null"/非法 JSON → **3 键空串对象**（无 update_time）</li>
 *   <li>键存在但该语言切片缺失或为空 → **空数组 []**</li>
 * </ul>
 *
 * <p>副作用：无（只读 Redis）。
 */
@Schema(
		name = "ThemeFrontTdkSuccessEnvelope",
		description = "TDK 配置成功信封（标准 ApiResult；data 为 4 键对象 / 3 键空串对象 / 空数组 []）")
public class ThemeFrontTdkSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "TDK 切片（命中 4 键；键缺失 3 键空串；语言切片缺失 → **空数组 []**）",
			oneOf = {ThemeFrontTdkDataDoc.class, List.class})
	public Object data;

	@Schema(name = "ThemeFrontTdkData", description = "TDK 配置（命中切片 4 键；默认形态无 update_time）")
	public static class ThemeFrontTdkDataDoc {

		@Schema(description = "页面标题（默认空串）", example = "示例商城")
		public String title;

		@Schema(description = "meta description（默认空串）", example = "精选好物")
		public String mate_description;

		@Schema(description = "meta keywords（默认空串；保存端已把中文逗号转英文）", example = "好物,精选")
		public String mate_keywords;

		@Schema(
				description = "更新时间（Unix 秒；**条件键**：保存过的切片才有，默认空串形态无此键）",
				example = "1764892800")
		public Integer update_time;
	}
}
