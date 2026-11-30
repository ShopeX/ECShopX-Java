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

package cn.shopex.ecshopx.datacube.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；添加监控链接成功信封（**标准 ApiResult**，{@code ApiResult.ok(dataRow)}，
 * SourcesMonitorsController:418；区别于列表/详情的 Dingo 仅 data 信封）。
 * data 恒 10 键（{@code MonitorsAddService.addMonitor}:79-92，下划线命名）：
 * monitor_id/company_id（≤Integer.MAX 为 Integer，否则 Long）/wxappid/nick_name/monitor_path/
 * monitor_path_params/created/updated/page_name/regionauth_id。
 * 副作用：公司内 wxappid+monitor_path+params+regionauth 重复 → 422 此链接已经添加过，不能重复添加.；
 * 插入 Monitors（created/updated 当前秒，nick_name 取 WechatAuth）；操作日志写库失败吞掉。
 */
@Schema(name = "DatacubeMonitorsAddSuccessEnvelope")
public class DatacubeMonitorsAddSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "新建监控行（恒 10 键）")
	public DatacubeMonitorsAddDataDoc data;

	@Schema(name = "DatacubeMonitorsAddData")
	public static class DatacubeMonitorsAddDataDoc {

		@Schema(description = "新建监控 id（≤Integer.MAX_VALUE 为 Integer，否则 Long）", example = "1")
		public Integer monitor_id;

		@Schema(description = "公司 id（≤Integer.MAX_VALUE 为 Integer，否则 Long）", example = "1")
		public Integer company_id;

		@Schema(description = "小程序 appid", example = "wx1234567890abcdef")
		public String wxappid;

		@Schema(description = "小程序昵称（取 WechatAuth，null 归 \"\"）", example = "商城")
		public String nick_name;

		@Schema(description = "监控页面路径", example = "pages/index")
		public String monitor_path;

		@Schema(description = "监控页面参数（urlencode 拼接字符串，null 归 \"\"）", example = "id=1")
		public String monitor_path_params;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
		public Integer updated;

		@Schema(description = "页面名称（null 归 \"\"）", example = "首页")
		public String page_name;

		@Schema(description = "区域权限 id（null 归 \"\"）", example = "0")
		public String regionauth_id;
	}
}