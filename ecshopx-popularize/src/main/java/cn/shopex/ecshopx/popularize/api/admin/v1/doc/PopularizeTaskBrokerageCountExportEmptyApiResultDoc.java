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

package cn.shopex.ecshopx.popularize.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；任务佣金统计导出——两种空结果：
 * ① promoter_mobile 查无会员 → **标准 ApiResult {code:200,msg:success,data:{total_count:0,list:[]}}**
 * （PopularizeTaskBrokerageCountExportService:76-84）；
 * ② 过滤后 total=0 → **裸 JSON {"data":[]}**（BrokerageController:1015-1016，非 ApiResult）。
 */
@Schema(name = "PopularizeTaskBrokerageCountExportEmptyApiResult")
public class PopularizeTaskBrokerageCountExportEmptyApiResultDoc {

	@Schema(description = "业务码，固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，固定 success", example = "success")
	public String msg;

	@Schema(description = "空预览（恒 2 键）")
	public PopularizeTaskBrokerageCountExportEmptyDataDoc data;

	@Schema(name = "PopularizeTaskBrokerageCountExportEmptyData")
	public static class PopularizeTaskBrokerageCountExportEmptyDataDoc {

		@Schema(description = "恒整数 0", example = "0")
		public Integer total_count;

		@Schema(description = "恒空数组", example = "[]")
		public List<Object> list;
	}
}