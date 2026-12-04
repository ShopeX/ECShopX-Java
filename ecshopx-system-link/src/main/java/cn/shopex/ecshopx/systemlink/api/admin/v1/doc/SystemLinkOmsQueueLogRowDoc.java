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


package cn.shopex.ecshopx.systemlink.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；OMS 通信日志行（OmsQueueLogAdminService.toRowMap，**恒 13 键**）。
 */
@Schema(name = "SystemLinkOmsQueueLogRow")
public class SystemLinkOmsQueueLogRowDoc {

	@Schema(description = "日志ID", example = "1001")
	public Long id;

	@Schema(description = "公司ID", example = "1")
	public Long company_id;

	@Schema(description = "接口方向（request=出站请求 / response=入站回调失败记录）", example = "request")
	public String api_type;

	@Schema(description = "worker（出站=OMS 接口方法名；入站=回调标识）", example = "trade.create")
	public String worker;

	@Schema(description = "请求参数对象（JSON 解析；失败/非对象/空 → null；固定系统键+动态业务键见 ParamsDoc）")
	public SystemLinkOmsQueueLogParamsDoc params;

	@Schema(description = "响应结果对象（JSON 解析；失败/非对象（如空数组文本）/空 → null）")
	public SystemLinkOmsQueueLogResultDoc result;

	@Schema(description = "状态（success=成功 / fail=失败；实体默认 running；写入端仅传 success/fail）", example = "success")
	public String status;

	@Schema(description = "耗时（**字符串**，秒，保留 3 位；缺省 \"0\"）", example = "0.125")
	public String runtime;

	@Schema(description = "消息ID（响应 msg_id；可 null）", example = "msg-20261204-0001")
	public String msg_id;

	@Schema(description = "创建时间（Unix 秒）", example = "1764892800")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒；response 失败记录未设置为 null）", example = "1764892800")
	public Integer updated;

	@Schema(description = "创建时间格式化（yyyy-MM-dd HH:mm:ss 服务器默认时区；null 按 0 → 1970-01-01 08:00:00）", example = "2026-12-05 08:00:00")
	public String created_date;

	@Schema(description = "更新时间格式化（规则同 created_date）", example = "2026-12-05 08:00:00")
	public String updated_date;
}
