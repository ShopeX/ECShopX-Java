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

package cn.shopex.ecshopx.orders.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 疫情登记类目成功信封（标准 ApiResult，front WxappOrderController.epidemicRegisterMixedCats）。
 * 证据：WxappEpidemicRegisterMixedCatsService.epidemicRegisterMixedCats —— **纯静态枚举，无 DB/入参**。
 * data 恒 2 键：temperature=21 项（首「36.0℃及以下」+ 36.1℃…37.9℃ 步长 0.1 共 19 项 + 尾「38.0℃及以上」）；
 * job=20 项固定职业文案（非高危职业…集中隔离点和居家隔离服务人员）。
 * 只读无副作用；无业务失败分支。
 */
@Schema(name = "OrdersFrontEpidemicMixedCatSuccessEnvelope")
public class OrdersFrontEpidemicMixedCatSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "静态枚举（恒 2 键）")
	public OrdersFrontEpidemicMixedCatDataDoc data;

	@Schema(name = "OrdersFrontEpidemicMixedCatData")
	public static class OrdersFrontEpidemicMixedCatDataDoc {

		@Schema(description = "体温选项（恒 21 项：36.0℃及以下 / 36.1℃…37.9℃ 步长 0.1 / 38.0℃及以上）",
				example = "[\"36.0℃及以下\",\"36.1℃\",\"36.2℃\",\"37.9℃\",\"38.0℃及以上\"]")
		public List<String> temperature;

		@Schema(description = "职业选项（恒 20 项固定文案）",
				example = "[\"非高危职业\",\"进口冷链\",\"口岸检疫\",\"公共交通\",\"生鲜市场\",\"船舶引航\",\"物流运输\",\"航空空勤\",\"家政护理\",\"保安保洁\",\"旅馆酒店\",\"维修装修\",\"个体经营\",\"出国学习工作\",\"教育培训\",\"环卫绿化\",\"养老院\",\"儿童福利院\",\"救助管理机构\",\"集中隔离点和居家隔离服务人员\"]")
		public List<String> job;
	}
}