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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；限购错误下载成功信封（**手工构建 {"data":{name,file}}，非 ApiResult，无 code/msg**，
 * LimitPromotionsController.exportErrorDesc 返回 ResponseEntity&lt;Map&gt;）。
 * data 恒 2 键：name=file_name+".xlsx"；file=xlsx 的 base64 data URL
 * （data:application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;base64,...）。
 * xlsx 单列「错误描述」表头 + error_desc 按 ";" 分段（空白段跳过，最多 100 行，超出追加「错误行数过多，系统仅显示前100行。」）。
 * 副作用：无（只读 promotions_limit + 生成 xlsx 字节）；GET 不触发 @ShopLog。@Activated(routeAlias="promotions.limit.error_desc.get")。
 */
@Schema(name = "PromotionsLimitErrorDescSuccessEnvelope")
public class PromotionsLimitErrorDescSuccessEnvelopeDoc {

	@Schema(description = "下载数据（恒 2 键；**外层无 code/msg**）")
	public PromotionsLimitErrorDescDataDoc data;

	@Schema(name = "PromotionsLimitErrorDescData")
	public static class PromotionsLimitErrorDescDataDoc {

		@Schema(description = "文件名（=请求 file_name + \".xlsx\"）", example = "限购错误.xlsx")
		public String name;

		@Schema(description = "xlsx base64 data URL（data:application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;base64,{bytes}）",
				example = "data:application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;base64,UEsDBBQAAAAIAA==")
		public String file;
	}
}