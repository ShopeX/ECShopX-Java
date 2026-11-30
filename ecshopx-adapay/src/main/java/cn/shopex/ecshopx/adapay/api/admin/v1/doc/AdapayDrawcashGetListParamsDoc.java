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

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；提现记录 query 参数 params（JSON 对象字符串）内被读取的 6 键。
 * 证据：{@code AdapayDrawCashWithdrawService.getList}（readListParamsJsonTree /
 * readListIntParam / listTextParam）。非法 JSON / 非对象按空对象处理（全部默认）。
 */
@Schema(
		name = "AdapayDrawcashGetListParams",
		description = "params JSON 字符串内的过滤/分页键（本 schema 描述解析后的对象结构，传输时须序列化为字符串）")
public class AdapayDrawcashGetListParamsDoc {

	@Schema(description = "页码；缺省 1；<1 或非整数归 1（宽松解析：整数或数字字符串）", example = "1")
	public Integer page;

	@Schema(description = "每页条数；缺省 20；<1 或非整数归 20", example = "20")
	public Integer page_size;

	@Schema(
			description = "提现订单号精确过滤（trim）；可选",
			example = "CS_20231127120000123456")
	public String order_no;

	@Schema(
			description =
					"创建时间起；须与 end_time 同时非空才生效；yyyy-MM-dd（取当天 00:00:00）或"
							+ " yyyy-MM-dd HH:mm:ss / yyyy-MM-dd H:mm:ss / ISO yyyy-MM-dd'T'HH:mm:ss"
							+ "（Asia/Shanghai）；两端任一解析失败则整个时间过滤忽略",
			example = "2023-11-01")
	public String begin_time;

	@Schema(
			description = "创建时间止；须与 begin_time 同时非空；日期形态取当天 23:59:59",
			example = "2023-11-30 23:59:59")
	public String end_time;

	@Schema(
			description = "提现状态精确过滤（trim）：succeeded / failed / pending；可选",
			example = "succeeded")
	public String status;
}