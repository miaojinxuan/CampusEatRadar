(function () {
    var canteen = document.getElementById('canteenId');
    var stall = document.getElementById('stallId');
    if (!canteen || !stall) {
        return;
    }

    var options = Array.prototype.slice.call(stall.options).map(function (option) {
        return {
            value: option.value,
            text: option.textContent,
            canteen: option.getAttribute('data-canteen')
        };
    });

    canteen.addEventListener('change', function () {
        var canteenId = canteen.value;
        var current = stall.value;
        stall.innerHTML = '';

        options.forEach(function (item) {
            if (item.value === '' || !canteenId || item.canteen === canteenId) {
                var option = document.createElement('option');
                option.value = item.value;
                option.textContent = item.text;
                if (item.value === current) {
                    option.selected = true;
                }
                stall.appendChild(option);
            }
        });

        if (stall.value !== current) {
            stall.value = '';
        }
    });
})();
