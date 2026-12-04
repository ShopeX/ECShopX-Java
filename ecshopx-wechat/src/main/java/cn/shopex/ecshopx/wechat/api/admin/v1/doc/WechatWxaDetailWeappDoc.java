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


package cn.shopex.ecshopx.wechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；授权小程序详情 weapp 子对象（toAuthorizerListStyleMap 恒 12 键；无 weapp 行时整体为 "" 空串）。
 */
@Schema(name = "WechatWxaDetailWeapp")
public class WechatWxaDetailWeappDoc {

	@Schema(description = "小程序 appid", example = "wx1234567890abcdef")
	public String authorizer_appid;

	@Schema(description = "操作者ID", example = "10")
	public Long operator_id;

	@Schema(description = "公司ID", example = "1")
	public Long company_id;

	@Schema(description = "审核驳回原因", example = "")
	public String reason;

	@Schema(description = "审核状态", example = "0")
	public Integer audit_status;

	@Schema(description = "发布状态", example = "0")
	public Integer release_status;

	@Schema(description = "审核时间（Unix 秒字符串）", example = "1764892800")
	public String audit_time;

	@Schema(description = "模板ID（int 化）", example = "0")
	public Integer template_id;

	@Schema(description = "模板 key", example = "yykweishop")
	public String template_name;

	@Schema(description = "模板版本", example = "1")
	public String template_ver;

	@Schema(description = "发布版本", example = "1.0.0")
	public String release_ver;

	@Schema(description = "访问状态（列名 visitstatus）", example = "1")
	public Integer visitstatus;
}
