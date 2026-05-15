// 科室项目分布饼图配置
export const getDeptProjectPieOption = (data = []) => {
  return {
    tooltip: {
      trigger: 'item',
      formatter: '{a} <br/>{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      right: '5%',
      top: 'center',
      itemWidth: 12,
      itemHeight: 12,
      textStyle: {
        fontSize: 12,
        color: '#606266'
      }
    },
    color: ['#2c80ff', '#67c23a', '#e6a23c', '#f56c6c', '#909399', '#00bcd4', '#9c27b0'],
    series: [
      {
        name: '项目分布',
        type: 'pie',
        radius: ['45%', '70%'],
        center: ['35%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 6,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false,
          position: 'center'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 16,
            fontWeight: 'bold',
            formatter: '{b}\n{c}项'
          }
        },
        labelLine: {
          show: false
        },
        data
      }
    ]
  }
}

// 经费使用情况柱状图配置
export const getFundBarOption = (categories = [], budgetData = [], usedData = []) => {
  return {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      },
      formatter: (params) => {
        let result = `${params[0].name}<br/>`
        params.forEach((item) => {
          result += `${item.marker}${item.seriesName}: ${item.value}万元<br/>`
        })
        return result
      }
    },
    legend: {
      data: ['预算金额', '已使用'],
      top: 0,
      textStyle: {
        fontSize: 12,
        color: '#606266'
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '15%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: categories,
      axisLine: {
        lineStyle: {
          color: '#dcdfe6'
        }
      },
      axisLabel: {
        color: '#606266',
        fontSize: 11,
        rotate: categories.length > 6 ? 30 : 0
      }
    },
    yAxis: {
      type: 'value',
      name: '金额(万元)',
      nameTextStyle: {
        color: '#909399',
        fontSize: 11
      },
      axisLine: {
        show: false
      },
      axisTick: {
        show: false
      },
      axisLabel: {
        color: '#606266',
        fontSize: 11
      },
      splitLine: {
        lineStyle: {
          color: '#f0f0f0',
          type: 'dashed'
        }
      }
    },
    series: [
      {
        name: '预算金额',
        type: 'bar',
        barWidth: '35%',
        itemStyle: {
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [
              { offset: 0, color: '#2c80ff' },
              { offset: 1, color: '#69b1ff' }
            ]
          },
          borderRadius: [4, 4, 0, 0]
        },
        data: budgetData
      },
      {
        name: '已使用',
        type: 'bar',
        barWidth: '35%',
        itemStyle: {
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [
              { offset: 0, color: '#67c23a' },
              { offset: 1, color: '#95d475' }
            ]
          },
          borderRadius: [4, 4, 0, 0]
        },
        data: usedData
      }
    ]
  }
}

// 项目趋势折线图配置
export const getProjectTrendOption = (months = [], applyData = [], finishData = []) => {
  return {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'cross',
        label: {
          backgroundColor: '#1a3a5f'
        }
      }
    },
    legend: {
      data: ['立项数', '结题数'],
      top: 0,
      textStyle: {
        fontSize: 12,
        color: '#606266'
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '15%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: months,
      axisLine: {
        lineStyle: {
          color: '#dcdfe6'
        }
      },
      axisLabel: {
        color: '#606266',
        fontSize: 11
      }
    },
    yAxis: {
      type: 'value',
      name: '数量',
      nameTextStyle: {
        color: '#909399',
        fontSize: 11
      },
      axisLine: {
        show: false
      },
      axisTick: {
        show: false
      },
      axisLabel: {
        color: '#606266',
        fontSize: 11
      },
      splitLine: {
        lineStyle: {
          color: '#f0f0f0',
          type: 'dashed'
        }
      }
    },
    series: [
      {
        name: '立项数',
        type: 'line',
        smooth: true,
        symbol: 'circle',
        symbolSize: 8,
        lineStyle: {
          width: 3,
          color: '#2c80ff'
        },
        itemStyle: {
          color: '#2c80ff',
          borderWidth: 2,
          borderColor: '#fff'
        },
        areaStyle: {
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [
              { offset: 0, color: 'rgba(44, 128, 255, 0.3)' },
              { offset: 1, color: 'rgba(44, 128, 255, 0.05)' }
            ]
          }
        },
        data: applyData
      },
      {
        name: '结题数',
        type: 'line',
        smooth: true,
        symbol: 'circle',
        symbolSize: 8,
        lineStyle: {
          width: 3,
          color: '#67c23a'
        },
        itemStyle: {
          color: '#67c23a',
          borderWidth: 2,
          borderColor: '#fff'
        },
        areaStyle: {
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [
              { offset: 0, color: 'rgba(103, 194, 58, 0.3)' },
              { offset: 1, color: 'rgba(103, 194, 58, 0.05)' }
            ]
          }
        },
        data: finishData
      }
    ]
  }
}

// 成果类型分布饼图
export const getAchievementPieOption = (data = []) => {
  return {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c}项 ({d}%)'
    },
    legend: {
      bottom: '5%',
      left: 'center',
      itemWidth: 12,
      itemHeight: 12,
      textStyle: {
        fontSize: 12,
        color: '#606266'
      }
    },
    color: ['#2c80ff', '#67c23a', '#e6a23c', '#f56c6c', '#9c27b0'],
    series: [
      {
        type: 'pie',
        radius: ['40%', '65%'],
        center: ['50%', '40%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 6,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: true,
          position: 'outside',
          formatter: '{b}\n{c}项',
          fontSize: 11,
          color: '#606266'
        },
        labelLine: {
          show: true,
          length: 10,
          length2: 15
        },
        data
      }
    ]
  }
}
