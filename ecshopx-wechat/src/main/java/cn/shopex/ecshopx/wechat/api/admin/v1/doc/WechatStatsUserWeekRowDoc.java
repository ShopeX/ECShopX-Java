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
 * 仅 OpenAPI 文档；最近七天用户数据行（**恒 7 行**，today-7..today-1 逐日；行恒 5 键）。
 * new_user/cancel_user 同日多来源累加；add_user=new_user-cancel_user；cumulate_user 取 getusercumulate 同日行（缺失 0）。
 * 业务时区 ecshopx.wechat.stats.business-zone-id（缺省系统时区）。
 */
@Schema(name = "WechatStatsUserWeekRow")
public class WechatStatsUserWeekRowDoc {

	@Schema(description = "日期（yyyy-MM-dd）", example = "2026-11-27")
	public String ref_date;

	@Schema(description = "新增用户数（同日累加；缺失 0）", example = "12")
	public Integer new_user;

	@Schema(description = "取消关注数（同日累加；缺失 0）", example = "2")
	public Integer cancel_user;

	@Schema(description = "净增用户数（new_user-cancel_user）", example = "10")
	public Integer add_user;

	@Schema(description = "累计用户数（getusercumulate 同日；缺失 0）", example = "1500")
	public Integer cumulate_user;
}
