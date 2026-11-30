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

package cn.shopex.ecshopx.adapay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；成功信封，对应运行时 {@code ApiResult.ok(Map)}
 * （getDrawCashConfig：data 固定 4 键 draw_limit/auto_config/draw_limit_list/cash_type_options）。
 */
@Schema(name = "AdapayDrawCashConfigGetSuccessEnvelope")
public class AdapayDrawCashConfigGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "提现限额配置")
	public AdapayDrawCashConfigGetDataDoc data;

	@Schema(name = "AdapayDrawCashConfigGetData")
	public static class AdapayDrawCashConfigGetDataDoc {

		@Schema(
				description = "全公司暂冻额度：0 配置时为数值 0；否则元（两位小数字符串，Redis 分值 /100）",
				example = "100.00")
		public Object draw_limit;

		@Schema(
				description =
						"自动提现配置：未配置为 []；已配置为对象，固定 7 键（写入端 setDrawCashConfig）："
								+ "auto_draw_cash（Y/N）、auto_type（day/month）、auto_day、auto_time（HH:mm）、"
								+ "min_cash、cash_type（T1/D1/D0）、next_time（Unix 秒）",
				example = "{\"auto_draw_cash\":\"N\",\"auto_type\":\"\",\"auto_day\":\"\",\"auto_time\":\"\","
						+ "\"min_cash\":\"\",\"cash_type\":\"\",\"next_time\":0}")
		public Object auto_config;

		@ArraySchema(
				schema = @Schema(implementation = AdapayDrawCashConfigLimitRowDoc.class),
				arraySchema =
						@Schema(description = "按会员覆盖的暂冻额度列表（Redis 覆盖 map 与会员表交集）；未配置为 []"))
		public List<AdapayDrawCashConfigLimitRowDoc> draw_limit_list;

		@Schema(
				description =
						"取现类型下拉，固定 [{label:T+1取现,value:T1},{label:D+1取现,value:D1},{label:即时取现,value:D0}]",
				example = "[{\"label\":\"T+1取现\",\"value\":\"T1\"},{\"label\":\"D+1取现\",\"value\":\"D1\"},"
						+ "{\"label\":\"即时取现\",\"value\":\"D0\"}]")
		public Object cash_type_options;
	}
}