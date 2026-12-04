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
 * 仅 OpenAPI 文档；OMS 通信日志 params（**请求参数 JSON 解析为对象**；解析失败/非对象/空 → null）。
 * 固定可证键（SaasErpMatrixOutboundClient 系统参数）：method/certi_id/from_node_id/from_api_v/to_node_id/timestamp/format/
 * date/refresh_time/v/app_id/node_type/task/_id/sign；**业务数据键随 method 动态**（如订单同步含 tid），运行时透传。
 * response 类型日志的 params 为回调原文 JSON（键集由第三方决定）。
 */
@Schema(name = "SystemLinkOmsQueueLogParams")
public class SystemLinkOmsQueueLogParamsDoc {

	@Schema(description = "OMS 接口方法名", example = "trade.create")
	public String method;

	@Schema(description = "证书ID", example = "cert-001")
	public String certi_id;

	@Schema(description = "来源节点ID", example = "node-shop-01")
	public String from_node_id;

	@Schema(description = "来源 API 版本（恒 1.0）", example = "1.0")
	public String from_api_v;

	@Schema(description = "目标节点ID（ERP 绑定）", example = "node-erp-01")
	public String to_node_id;

	@Schema(description = "时间戳（请求时刻）", example = "2026-12-04 10:00:00")
	public String timestamp;

	@Schema(description = "格式（恒 json）", example = "json")
	public String format;

	@Schema(description = "日期（同 timestamp）", example = "2026-12-04 10:00:00")
	public String date;

	@Schema(description = "刷新时间（同 timestamp）", example = "2026-12-04 10:00:00")
	public String refresh_time;

	@Schema(description = "版本（恒 1.0）", example = "1.0")
	public String v;

	@Schema(description = "校验 app_id", example = "app-001")
	public String app_id;

	@Schema(description = "节点类型（恒 ecos.ome）", example = "ecos.ome")
	public String node_type;

	@Schema(description = "任务ID", example = "task-20261204-0001")
	public String task;

	@Schema(description = "关联ID（rel_{from}_{method}_{to}）", example = "rel_node-shop-01_trade.create_node-erp-01")
	public String _id;

	@Schema(description = "签名", example = "A1B2C3D4E5F6")
	public String sign;

	@Schema(description = "业务数据键动态透传（随 method；样例为订单同步 tid）", example = "{\"tid\":\"7001\"}")
	public java.util.Map<String, Object> extra;
}
