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

package cn.shopex.ecshopx.espier.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；获取商家易联云列表成功信封（**标准 ApiResult**，{@code ApiResult.ok(out)}，
 * PrinterController.getPrinterList）。data 恒 2 键 total_count/list，证据：
 * {@code PrinterShopApplicationService.lists}：COUNT WHERE company_id；total_count=0 → list=[]；
 * 否则 ORDER BY id DESC，pageSize&gt;0 时 LIMIT pageSize OFFSET max(page-1,0)（pageSize≤0 不分页返回全量）；
 * 行恒 7 固定键：id/name/type/company_id/distributor_id/app_terminal/app_key（Printer 实体，distributor_id 为字符串列）。
 * {@code CommonLangModReadService.mergeEspierPrinterListNameForLocale}：请求语种存在非空译文时覆盖 name
 * 并**追加条件键 name_lang**（单条目映射 {规范语言标签: 译文}，规范码固定六种：zh-CN/en-CN/ar-SA/zh-TW/ja-JP/ru-RU，
 * 见 LanguageCanonicalCodes；无译文时行内无 name_lang 键）。
 * 请求语种由 CountryCodeLocaleFilter 解析：query country_code 优先，回落 Accept-Language 首标签；非法/缺省 → zh-CN。
 * @Activated(routeAlias="espier.printer.shop.list")。
 */
@Schema(name = "EspierPrinterShopListSuccessEnvelope")
public class EspierPrinterShopListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "分页结果（恒 2 键 total_count/list）")
	public EspierPrinterShopListDataDoc data;

	@Schema(name = "EspierPrinterShopListData")
	public static class EspierPrinterShopListDataDoc {

		@Schema(description = "本公司打印机总数（COUNT，不受分页影响）", example = "2")
		public Long total_count;

		@ArraySchema(
				schema = @Schema(implementation = EspierPrinterShopListRowDoc.class),
				arraySchema =
						@Schema(description = "打印机行数组（id 倒序；每行恒 7 固定键，请求语种有非空译文时追加 name_lang；total_count=0 时空数组）"))
		public List<EspierPrinterShopListRowDoc> list;
	}

	@Schema(name = "EspierPrinterShopListRow")
	public static class EspierPrinterShopListRowDoc {

		@Schema(description = "打印机主键 ID", example = "1")
		public Long id;

		@Schema(description = "打印机名称（请求语种存在非空译文时被覆盖）", example = "前台打印机")
		public String name;

		@Schema(description = "打印机类型（当前仅 yilianyun 易联云）", example = "yilianyun")
		public String type;

		@Schema(description = "公司 ID（来自 JWT，与查询条件一致）", example = "1")
		public Long company_id;

		@Schema(description = "关联店铺（字符串列；平台为空串/0 形态由写入端决定）", example = "0")
		public String distributor_id;

		@Schema(description = "打印机终端号", example = "4004558888")
		public String app_terminal;

		@Schema(description = "打印机秘钥", example = "abc123secret")
		public String app_key;

		@Schema(
				type = "object",
				description = "条件键：仅请求语种存在非空译文时出现。单条目映射 {规范语言标签: 译文}；"
						+ "键取值固定六种规范码之一：zh-CN/en-CN/ar-SA/zh-TW/ja-JP/ru-RU（LanguageCanonicalCodes，别名如 en-us 归一为 en-CN）",
				example = "{\"en-CN\":\"Front Desk Printer\"}")
		public Object name_lang;
	}
}